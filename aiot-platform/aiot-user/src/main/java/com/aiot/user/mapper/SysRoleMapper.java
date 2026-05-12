package com.aiot.user.mapper;

import com.aiot.user.entity.SysRole;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色Mapper接口
 * 提供角色数据的数据库操作方法
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {
    
    /**
     * 根据角色编码查询角色
     * @param roleCode 角色编码
     * @return 角色实体
     */
    SysRole selectByRoleCode(@Param("roleCode") String roleCode);
    
    /**
     * 查询用户的角色列表
     * @param userId 用户ID
     * @return 角色列表
     */
    List<SysRole> selectRolesByUserId(@Param("userId") Long userId);
    
    /**
     * 查询角色的权限列表
     * @param roleId 角色ID
     * @return 权限编码列表
     */
    List<String> selectPermissionCodesByRoleId(@Param("roleId") Long roleId);
    
    /**
     * 批量插入角色权限关联
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     */
    void insertRolePermissions(@Param("roleId") Long roleId, @Param("permissionIds") List<Long> permissionIds);
    
    /**
     * 删除角色的所有权限
     * @param roleId 角色ID
     */
    void deleteRolePermissions(@Param("roleId") Long roleId);
}