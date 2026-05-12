package com.aiot.user.controller;

import com.aiot.user.dto.UserCreateDTO;
import com.aiot.user.dto.UserDetailDTO;
import com.aiot.user.dto.UserLoginDTO;
import com.aiot.user.service.UserService;
import com.aiot.common.core.result.Result;
import com.aiot.common.core.page.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 认证控制器
 * 提供用户登录和登出接口
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@Tag(name = "用户认证", description = "用户登录、登出等认证相关接口")
public class AuthController {
    
    private final UserService userService;
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户使用用户名和密码登录系统")
    public Result<UserDetailDTO> login(@Valid @RequestBody UserLoginDTO dto, HttpServletRequest request) {
        String ipAddress = getClientIpAddress(request);
        return Result.success(userService.login(dto, ipAddress));
    }
    
    /**
     * 用户登出
     */
    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "用户退出登录")
    public Result<Void> logout(@RequestParam Long userId) {
        userService.logout(userId);
        return Result.success();
    }
    
    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 如果是多个IP，取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}