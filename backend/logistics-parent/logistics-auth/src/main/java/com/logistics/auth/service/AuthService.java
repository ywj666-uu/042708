package com.logistics.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.logistics.auth.dto.LoginDTO;
import com.logistics.auth.dto.RegisterDTO;
import com.logistics.auth.entity.SysUser;
import com.logistics.auth.mapper.SysUserMapper;
import com.logistics.auth.vo.LoginVO;
import com.logistics.common.exception.BusinessException;
import com.logistics.common.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper sysUserMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public LoginVO login(LoginDTO dto) {
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, dto.getUsername());
        SysUser user = sysUserMapper.selectOne(queryWrapper);

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        if (user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        String token = JwtUtil.generateToken(user.getId(), user.getUsername(), user.getTenantId());
        String refreshToken = JwtUtil.generateToken(user.getId(), user.getUsername(), user.getTenantId());

        redisTemplate.opsForValue().set("token:" + user.getId(), token, 24, TimeUnit.HOURS);
        redisTemplate.opsForValue().set("refresh_token:" + user.getId(), refreshToken, 7, TimeUnit.DAYS);

        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setTenantId(user.getTenantId());
        vo.setToken(token);
        vo.setRefreshToken(refreshToken);

        return vo;
    }

    public void register(RegisterDTO dto) {
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, dto.getUsername());
        Long count = sysUserMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setStatus(1);
        user.setTenantId(1L); 

        sysUserMapper.insert(user);
    }

    public void logout(Long userId) {
        redisTemplate.delete("token:" + userId);
        redisTemplate.delete("refresh_token:" + userId);
    }

    public LoginVO refreshToken(String refreshToken) {
        if (!JwtUtil.validateToken(refreshToken)) {
            throw new BusinessException("Refresh Token无效或已过期");
        }

        Long userId = JwtUtil.getUserId(refreshToken);
        String storedRefreshToken = (String) redisTemplate.opsForValue().get("refresh_token:" + userId);

        if (!refreshToken.equals(storedRefreshToken)) {
            throw new BusinessException("Refresh Token无效");
        }

        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getId, userId);
        SysUser user = sysUserMapper.selectOne(queryWrapper);

        if (user == null || user.getStatus() != 1) {
            throw new BusinessException("账号不存在或已被禁用");
        }

        String newToken = JwtUtil.generateToken(user.getId(), user.getUsername(), user.getTenantId());
        String newRefreshToken = JwtUtil.generateToken(user.getId(), user.getUsername(), user.getTenantId());

        redisTemplate.opsForValue().set("token:" + user.getId(), newToken, 24, TimeUnit.HOURS);
        redisTemplate.opsForValue().set("refresh_token:" + user.getId(), newRefreshToken, 7, TimeUnit.DAYS);

        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setTenantId(user.getTenantId());
        vo.setToken(newToken);
        vo.setRefreshToken(newRefreshToken);

        return vo;
    }
}
