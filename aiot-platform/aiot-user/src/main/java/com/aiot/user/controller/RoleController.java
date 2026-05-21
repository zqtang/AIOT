package com.aiot.user.controller;

import com.aiot.user.dto.RoleCreateDTO;
import com.aiot.user.dto.RoleDetailDTO;
import com.aiot.user.dto.RoleUpdateDTO;
import com.aiot.user.service.RoleService;
import com.aiot.common.core.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 * 提供角色和权限管理的RESTful API接口
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/role")
@Tag(name = "角色管理", description = "角色的增删改查、权限分配等管理接口")
public class RoleController {
    
    private final RoleService roleService;
    
    /**
     * 创建角色
     */
    @PostMapping
    @Operation(summary = "创建角色", description = "创建新角色")
    public Result<Long> createRole(@RequestBody RoleCreateDTO dto) {
        return Result.success(roleService.createRole(dto));
    }
    
    /**
     * 更新角色
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新角色", description = "更新角色信息")
    public Result<Void> updateRole(@PathVariable Long id, @RequestBody RoleUpdateDTO dto) {
        roleService.updateRole(id, dto);
        return Result.success();
    }
    
    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色", description = "删除指定角色")
    public Result<Void> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success();
    }
    
    /**
     * 获取角色详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取角色详情", description = "根据ID获取角色详细信息")
    public Result<RoleDetailDTO> getRole(@PathVariable Long id) {
        return Result.success(roleService.getRole(id));
    }
    
    /**
     * 查询角色列表
     */
    @GetMapping
    @Operation(summary = "查询角色列表", description = "查询所有角色")
    public Result<List<RoleDetailDTO>> listRoles() {
        return Result.success(roleService.listRoles());
    }
    
    /**
     * 分配权限
     */
    @PutMapping("/{id}/permissions")
    @Operation(summary = "分配权限", description = "为角色分配权限")
    public Result<Void> assignPermissions(@PathVariable Long id, @RequestBody List<Long> permissionIds) {
        roleService.assignPermissions(id, permissionIds);
        return Result.success();
    }
}