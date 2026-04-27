package com.logistics.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.logistics.common.context.UserContext;
import com.logistics.common.exception.BusinessException;
import com.logistics.system.dto.MenuDTO;
import com.logistics.system.entity.SysMenu;
import com.logistics.system.mapper.SysMenuMapper;
import com.logistics.system.vo.MenuTreeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysMenuService {

    private final SysMenuMapper sysMenuMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String MENU_CACHE_PREFIX = "menu:";
    private static final String PERMISSION_CACHE_PREFIX = "permission:";

    public List<MenuTreeVO> getMenuTree() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        String cacheKey = MENU_CACHE_PREFIX + userId;
        @SuppressWarnings("unchecked")
        List<MenuTreeVO> cached = (List<MenuTreeVO>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        List<SysMenu> menus = sysMenuMapper.selectMenusByUserId(userId);
        List<MenuTreeVO> menuTree = buildMenuTree(menus);
        
        redisTemplate.opsForValue().set(cacheKey, menuTree, 1, TimeUnit.HOURS);
        return menuTree;
    }

    public Set<String> getUserPermissions() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }

        String cacheKey = PERMISSION_CACHE_PREFIX + userId;
        @SuppressWarnings("unchecked")
        Set<String> cached = (Set<String>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        List<String> permissions = sysMenuMapper.selectPermissionsByUserId(userId);
        Set<String> permissionSet = new HashSet<>(permissions);
        
        redisTemplate.opsForValue().set(cacheKey, permissionSet, 1, TimeUnit.HOURS);
        return permissionSet;
    }

    public List<MenuTreeVO> getAllMenuTree() {
        LambdaQueryWrapper<SysMenu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(SysMenu::getSort);
        List<SysMenu> menus = sysMenuMapper.selectList(queryWrapper);
        return buildMenuTree(menus);
    }

    public MenuTreeVO getById(Long id) {
        SysMenu menu = sysMenuMapper.selectById(id);
        if (menu == null) {
            throw new BusinessException("菜单不存在");
        }
        MenuTreeVO vo = new MenuTreeVO();
        BeanUtils.copyProperties(menu, vo);
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public void create(MenuDTO dto) {
        LambdaQueryWrapper<SysMenu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysMenu::getMenuCode, dto.getMenuCode());
        Long count = sysMenuMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BusinessException("菜单编码已存在");
        }

        SysMenu menu = new SysMenu();
        BeanUtils.copyProperties(dto, menu);
        menu.setStatus(1);
        sysMenuMapper.insert(menu);
        clearMenuCache();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, MenuDTO dto) {
        SysMenu menu = sysMenuMapper.selectById(id);
        if (menu == null) {
            throw new BusinessException("菜单不存在");
        }

        if (dto.getMenuCode() != null && !dto.getMenuCode().equals(menu.getMenuCode())) {
            LambdaQueryWrapper<SysMenu> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SysMenu::getMenuCode, dto.getMenuCode());
            queryWrapper.ne(SysMenu::getId, id);
            Long count = sysMenuMapper.selectCount(queryWrapper);
            if (count > 0) {
                throw new BusinessException("菜单编码已存在");
            }
        }

        BeanUtils.copyProperties(dto, menu);
        sysMenuMapper.updateById(menu);
        clearMenuCache();
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        SysMenu menu = sysMenuMapper.selectById(id);
        if (menu == null) {
            throw new BusinessException("菜单不存在");
        }

        LambdaQueryWrapper<SysMenu> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysMenu::getParentId, id);
        Long childCount = sysMenuMapper.selectCount(queryWrapper);
        if (childCount > 0) {
            throw new BusinessException("存在子菜单，无法删除");
        }

        sysMenuMapper.deleteById(id);
        clearMenuCache();
    }

    private List<MenuTreeVO> buildMenuTree(List<SysMenu> menus) {
        Map<Long, MenuTreeVO> menuMap = new HashMap<>();
        List<MenuTreeVO> rootMenus = new ArrayList<>();

        for (SysMenu menu : menus) {
            MenuTreeVO vo = new MenuTreeVO();
            BeanUtils.copyProperties(menu, vo);
            vo.setChildren(new ArrayList<>());
            menuMap.put(menu.getId(), vo);
        }

        for (SysMenu menu : menus) {
            MenuTreeVO vo = menuMap.get(menu.getId());
            if (menu.getParentId() == null || menu.getParentId() == 0) {
                rootMenus.add(vo);
            } else {
                MenuTreeVO parent = menuMap.get(menu.getParentId());
                if (parent != null) {
                    parent.getChildren().add(vo);
                }
            }
        }

        return rootMenus.stream()
                .sorted(Comparator.comparing(MenuTreeVO::getSort, Comparator.nullsFirst(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    private void clearMenuCache() {
        Set<String> keys = redisTemplate.keys(MENU_CACHE_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
        keys = redisTemplate.keys(PERMISSION_CACHE_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}
