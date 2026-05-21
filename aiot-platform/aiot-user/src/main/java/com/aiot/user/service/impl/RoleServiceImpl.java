package com.aiot.user.service.impl;

import com.aiot.user.dto.RoleCreateDTO;
import com.aiot.user.dto.RoleDetailDTO;
import com.aiot.user.dto.RoleUpdateDTO;
import com.aiot.user.entity.SysRole;
import com.aiot.user.mapper.SysRoleMapper;
import com.aiot.user.service.RoleService;
import com.aiot.common.core.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现类
 * 实现角色管理业务逻辑，包括角色CRUD和权限分配
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {
    
    private final SysRoleMapper sysRoleMapper;
    
    /**
     * 预置角色定义
     */
    private static final String[] SYSTEM_ROLES = {
        "SUPER_ADMIN",  // 超级管理员
        "TENANT_ADMIN", // 租户管理员
        "USER",         // 普通用户
        "GUEST"         // 访客
    };
    
    private static final String[] SYSTEM_ROLE_NAMES = {
        "超级管理员",
        "租户管理员",
        "普通用户",
        "访客"
    };
    
    @Override
    @Transactional
    public Long createRole(RoleCreateDTO dto) {
        // 检查角色编码是否已存在
        SysRole existingRole = sysRoleMapper.selectByRoleCode(dto.getRoleCode());
        if (existingRole != null) {
            throw new BusinessException("角色编码已存在");
        }
        
        SysRole role = new SysRole();
        role.setRoleName(dto.getRoleName());
        role.setRoleCode(dto.getRoleCode());
        role.setDescription(dto.getDescription());
        role.setStatus(dto.getStatus());
        role.setIsSystem(0); // 非系统角色
        
        sysRoleMapper.insert(role);
        log.info("创建角色成功: {}", role.getRoleCode());
        return role.getId();
    }
    
    @Override
    @Transactional
    public void updateRole(Long id, RoleUpdateDTO dto) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        
        // 系统角色不允许修改
        if (role.getIsSystem() == 1) {
            throw new BusinessException("系统预置角色不允许修改");
        }
        
        // 如果角色编码变更，检查是否已存在
        if (!role.getRoleCode().equals(dto.getRoleCode())) {
            SysRole existingRole = sysRoleMapper.selectByRoleCode(dto.getRoleCode());
            if (existingRole != null && !existingRole.getId().equals(id)) {
                throw new BusinessException("角色编码已存在");
            }
            role.setRoleCode(dto.getRoleCode());
        }
        
        role.setRoleName(dto.getRoleName());
        role.setDescription(dto.getDescription());
        role.setStatus(dto.getStatus());
        
        sysRoleMapper.updateById(role);
        log.info("更新角色成功: {}", id);
    }
    
    @Override
    @Transactional
    public void deleteRole(Long id) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        
        // 系统角色不允许删除
        if (role.getIsSystem() == 1) {
            throw new BusinessException("系统预置角色不允许删除");
        }
        
        sysRoleMapper.deleteById(id);
        log.info("删除角色成功: {}", id);
    }
    
    @Override
    public RoleDetailDTO getRole(Long id) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        return convertToDetailDTO(role);
    }
    
    @Override
    public List<RoleDetailDTO> listRoles() {
        List<SysRole> roles = sysRoleMapper.selectList(null);
        return roles.stream()
                .map(this::convertToDetailDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        SysRole role = sysRoleMapper.selectById(roleId);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        
        // 先删除原有权限
        sysRoleMapper.deleteRolePermissions(roleId);
        
        // 批量插入新权限
        if (permissionIds != null && !permissionIds.isEmpty()) {
            sysRoleMapper.insertRolePermissions(roleId, permissionIds);
        }
        
        log.info("为角色分配权限: {}", roleId);
    }
    
    @Override
    public List<String> getRolePermissions(Long roleId) {
        return sysRoleMapper.selectPermissionCodesByRoleId(roleId);
    }
    
    @Override
    @Transactional
    public void initSystemRoles() {
        for (int i = 0; i < SYSTEM_ROLES.length; i++) {
            String roleCode = SYSTEM_ROLES[i];
            String roleName = SYSTEM_ROLE_NAMES[i];
            
            // 如果角色已存在，跳过
            if (sysRoleMapper.selectByRoleCode(roleCode) != null) {
                continue;
            }
            
            SysRole role = new SysRole();
            role.setRoleName(roleName);
            role.setRoleCode(roleCode);
            role.setDescription("系统预置角色 - " + roleName);
            role.setStatus(1);
            role.setIsSystem(1);
            
            sysRoleMapper.insert(role);
            log.info("初始化系统角色: {}", roleCode);
        }
    }
    
    /**
     * 将角色实体转换为详情DTO
     */
    private RoleDetailDTO convertToDetailDTO(SysRole role) {
        RoleDetailDTO dto = new RoleDetailDTO();
        dto.setId(role.getId());
        dto.setRoleName(role.getRoleName());
        dto.setRoleCode(role.getRoleCode());
        dto.setDescription(role.getDescription());
        dto.setStatus(role.getStatus());
        dto.setIsSystem(role.getIsSystem());
        dto.setCreateTime(role.getCreateTime());
        dto.setUpdateTime(role.getUpdateTime());
        return dto;
    }
}