package com.aiot.user.service;

import com.aiot.user.dto.RoleCreateDTO;
import com.aiot.user.dto.RoleDetailDTO;
import com.aiot.user.dto.RoleUpdateDTO;

import java.util.List;

/**
 * 角色服务接口
 * 定义角色管理业务逻辑
 */
public interface RoleService {
    
    /**
     * 创建角色
     * @param dto 创建请求
     * @return 角色ID
     */
    Long createRole(RoleCreateDTO dto);
    
    /**
     * 更新角色
     * @param id 角色ID
     * @param dto 更新请求
     */
    void updateRole(Long id, RoleUpdateDTO dto);
    
    /**
     * 删除角色
     * @param id 角色ID
     */
    void deleteRole(Long id);
    
    /**
     * 获取角色详情
     * @param id 角色ID
     * @return 角色详情
     */
    RoleDetailDTO getRole(Long id);
    
    /**
     * 查询角色列表
     * @return 角色列表
     */
    List<RoleDetailDTO> listRoles();
    
    /**
     * 为角色分配权限
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     */
    void assignPermissions(Long roleId, List<Long> permissionIds);
    
    /**
     * 获取角色的权限列表
     * @param roleId 角色ID
     * @return 权限编码列表
     */
    List<String> getRolePermissions(Long roleId);
    
    /**
     * 初始化预置角色
     */
    void initSystemRoles();
}