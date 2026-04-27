package com.logistics.system.controller;

import com.logistics.common.core.Result;
import com.logistics.system.dto.MenuDTO;
import com.logistics.system.service.SysMenuService;
import com.logistics.system.vo.MenuTreeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@Api(tags = "菜单管理")
@RestController
@RequestMapping("/system/menu")
@RequiredArgsConstructor
public class MenuController {

    private final SysMenuService sysMenuService;

    @ApiOperation("获取当前用户的菜单树")
    @GetMapping("/tree")
    public Result<List<MenuTreeVO>> getMenuTree() {
        List<MenuTreeVO> menuTree = sysMenuService.getMenuTree();
        return Result.success(menuTree);
    }

    @ApiOperation("获取当前用户的权限列表")
    @GetMapping("/permissions")
    public Result<Set<String>> getUserPermissions() {
        Set<String> permissions = sysMenuService.getUserPermissions();
        return Result.success(permissions);
    }

    @ApiOperation("获取所有菜单树（管理员用）")
    @GetMapping("/all")
    public Result<List<MenuTreeVO>> getAllMenuTree() {
        List<MenuTreeVO> menuTree = sysMenuService.getAllMenuTree();
        return Result.success(menuTree);
    }

    @ApiOperation("根据ID查询菜单")
    @GetMapping("/{id}")
    public Result<MenuTreeVO> getById(@ApiParam("菜单ID") @PathVariable Long id) {
        MenuTreeVO vo = sysMenuService.getById(id);
        return Result.success(vo);
    }

    @ApiOperation("创建菜单")
    @PostMapping
    public Result<Void> create(@Validated @RequestBody MenuDTO dto) {
        sysMenuService.create(dto);
        return Result.success("创建成功", null);
    }

    @ApiOperation("更新菜单")
    @PutMapping("/{id}")
    public Result<Void> update(
            @ApiParam("菜单ID") @PathVariable Long id,
            @Validated @RequestBody MenuDTO dto) {
        sysMenuService.update(id, dto);
        return Result.success("更新成功", null);
    }

    @ApiOperation("删除菜单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("菜单ID") @PathVariable Long id) {
        sysMenuService.delete(id);
        return Result.success("删除成功", null);
    }
}
