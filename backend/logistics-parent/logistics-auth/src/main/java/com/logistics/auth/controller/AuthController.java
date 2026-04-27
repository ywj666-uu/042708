package com.logistics.auth.controller;

import com.logistics.auth.dto.LoginDTO;
import com.logistics.auth.dto.RegisterDTO;
import com.logistics.auth.service.AuthService;
import com.logistics.auth.vo.LoginVO;
import com.logistics.common.core.Result;
import com.logistics.common.context.UserContext;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "认证接口")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @ApiOperation("用户登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Validated @RequestBody LoginDTO dto) {
        LoginVO vo = authService.login(dto);
        return Result.success("登录成功", vo);
    }

    @ApiOperation("用户注册")
    @PostMapping("/register")
    public Result<Void> register(@Validated @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.success("注册成功", null);
    }

    @ApiOperation("用户登出")
    @PostMapping("/logout")
    public Result<Void> logout() {
        Long userId = UserContext.getUserId();
        if (userId != null) {
            authService.logout(userId);
        }
        return Result.success("登出成功", null);
    }

    @ApiOperation("刷新Token")
    @PostMapping("/refresh")
    public Result<LoginVO> refreshToken(@RequestHeader("X-Refresh-Token") String refreshToken) {
        LoginVO vo = authService.refreshToken(refreshToken);
        return Result.success("刷新成功", vo);
    }
}
