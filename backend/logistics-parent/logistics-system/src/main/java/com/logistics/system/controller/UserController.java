package com.logistics.system.controller;

import com.logistics.common.core.PageResult;
import com.logistics.common.core.Result;
import com.logistics.system.dto.UserDTO;
import com.logistics.system.service.SysUserService;
import com.logistics.system.vo.UserVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "用户管理")
@RestController
@RequestMapping("/system/user")
@RequiredArgsConstructor
public class UserController {

    private final SysUserService sysUserService;

    @ApiOperation("分页查询用户列表")
    @GetMapping("/page")
    public Result<PageResult<UserVO>> page(
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Integer pageSize,
            @ApiParam("用户名") @RequestParam(required = false) String username,
            @ApiParam("手机号") @RequestParam(required = false) String phone,
            @ApiParam("状态") @RequestParam(required = false) Integer status) {
        PageResult<UserVO> result = sysUserService.page(pageNum, pageSize, username, phone, status);
        return Result.success(result);
    }

    @ApiOperation("根据ID查询用户")
    @GetMapping("/{id}")
    public Result<UserVO> getById(@ApiParam("用户ID") @PathVariable Long id) {
        UserVO vo = sysUserService.getById(id);
        return Result.success(vo);
    }

    @ApiOperation("获取当前登录用户信息")
    @GetMapping("/current")
    public Result<UserVO> getCurrentUser() {
        UserVO vo = sysUserService.getCurrentUser();
        return Result.success(vo);
    }

    @ApiOperation("创建用户")
    @PostMapping
    public Result<Void> create(@Validated(UserDTO.Create.class) @RequestBody UserDTO dto) {
        sysUserService.create(dto);
        return Result.success("创建成功", null);
    }

    @ApiOperation("更新用户")
    @PutMapping("/{id}")
    public Result<Void> update(
            @ApiParam("用户ID") @PathVariable Long id,
            @Validated(UserDTO.Update.class) @RequestBody UserDTO dto) {
        sysUserService.update(id, dto);
        return Result.success("更新成功", null);
    }

    @ApiOperation("删除用户")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@ApiParam("用户ID") @PathVariable Long id) {
        sysUserService.delete(id);
        return Result.success("删除成功", null);
    }

    @ApiOperation("更新用户状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(
            @ApiParam("用户ID") @PathVariable Long id,
            @ApiParam("状态(1:启用 0:禁用)") @RequestParam Integer status) {
        sysUserService.updateStatus(id, status);
        return Result.success("状态更新成功", null);
    }
}
