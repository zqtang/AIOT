package com.aiot.user.controller;

import com.aiot.common.core.result.Result;
import com.aiot.user.dto.TenantCreateDTO;
import com.aiot.user.dto.TenantDetailDTO;
import com.aiot.user.service.TenantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 租户管理API控制器
 * 提供租户的CRUD操作接口
 */
@Tag(name = "租户管理")
@RestController
@RequestMapping("/api/tenant")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;

    /**
     * 创建租户
     */
    @Operation(summary = "创建租户")
    @PostMapping
    public Result<Long> createTenant(@Valid @RequestBody TenantCreateDTO dto) {
        Long tenantId = tenantService.createTenant(dto);
        return Result.success("租户创建成功", tenantId);
    }

    /**
     * 更新租户信息
     */
    @Operation(summary = "更新租户信息")
    @PutMapping("/{id}")
    public Result<Void> updateTenant(@PathVariable Long id, @Valid @RequestBody TenantCreateDTO dto) {
        tenantService.updateTenant(id, dto);
        return Result.success("租户更新成功");
    }

    /**
     * 删除租户
     */
    @Operation(summary = "删除租户")
    @DeleteMapping("/{id}")
    public Result<Void> deleteTenant(@PathVariable Long id) {
        tenantService.deleteTenant(id);
        return Result.success("租户删除成功");
    }

    /**
     * 获取租户详情
     */
    @Operation(summary = "获取租户详情")
    @GetMapping("/{id}")
    public Result<TenantDetailDTO> getTenant(@PathVariable Long id) {
        TenantDetailDTO tenant = tenantService.getTenantById(id);
        return Result.success(tenant);
    }

    /**
     * 获取租户列表
     */
    @Operation(summary = "获取租户列表")
    @GetMapping("/list")
    public Result<List<TenantDetailDTO>> listTenants() {
        List<TenantDetailDTO> tenants = tenantService.listTenants();
        return Result.success(tenants);
    }

    /**
     * 更新租户状态
     */
    @Operation(summary = "更新租户状态")
    @PatchMapping("/{id}/status")
    public Result<Void> updateTenantStatus(@PathVariable Long id, @RequestParam Integer status) {
        tenantService.updateTenantStatus(id, status);
        return Result.success("租户状态更新成功");
    }

    /**
     * 检查租户编码是否存在
     */
    @Operation(summary = "检查租户编码是否存在")
    @GetMapping("/check/{tenantCode}")
    public Result<Boolean> checkTenantCode(@PathVariable String tenantCode) {
        boolean exists = tenantService.existsByTenantCode(tenantCode);
        return Result.success(exists);
    }
}