package com.aiot.user.controller;

import com.aiot.user.dto.UserCreateDTO;
import com.aiot.user.dto.UserDetailDTO;
import com.aiot.user.service.UserService;
import com.aiot.common.core.result.Result;
import com.aiot.common.core.page.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理控制器
 * 提供用户管理的RESTful API接口
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
@Tag(name = "用户管理", description = "用户的增删改查、密码重置等管理接口")
public class UserController {
    
    private final UserService userService;
    
    /**
     * 创建用户
     */
    @PostMapping
    @Operation(summary = "创建用户", description = "创建新用户")
    public Result<Long> createUser(@Valid @RequestBody UserCreateDTO dto) {
        return Result.success(userService.createUser(dto));
    }
    
    /**
     * 更新用户
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新用户", description = "更新用户信息")
    public Result<Void> updateUser(@PathVariable Long id, @Valid @RequestBody UserCreateDTO dto) {
        userService.updateUser(id, dto);
        return Result.success();
    }
    
    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户", description = "删除指定用户")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }
    
    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取用户详情", description = "根据ID获取用户详细信息")
    public Result<UserDetailDTO> getUser(@PathVariable Long id) {
        return Result.success(userService.getUser(id));
    }
    
    /**
     * 查询用户列表
     */
    @GetMapping
    @Operation(summary = "查询用户列表", description = "分页查询用户列表")
    public Result<PageResult<UserDetailDTO>> listUsers(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(userService.listUsers(username, realName, status, pageNum, pageSize));
    }
    
    /**
     * 重置用户密码
     */
    @PostMapping("/{id}/password")
    @Operation(summary = "重置密码", description = "重置用户密码")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestParam String newPassword) {
        userService.resetPassword(id, newPassword);
        return Result.success();
    }
    
    /**
     * 更新用户状态
     */
    @PutMapping("/{id}/status")
    @Operation(summary = "更新用户状态", description = "启用或禁用用户")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return Result.success();
    }
}