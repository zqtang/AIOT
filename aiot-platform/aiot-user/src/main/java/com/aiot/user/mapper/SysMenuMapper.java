package com.aiot.user.mapper;

import com.aiot.user.entity.SysMenu;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单Mapper接口
 * 提供菜单数据的数据库操作方法
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {
    
    /**
     * 查询用户的菜单列表
     * @param userId 用户ID
     * @param type 菜单类型（可选）
     * @return 菜单列表
     */
    List<SysMenu> selectMenusByUserId(@Param("userId") Long userId, @Param("type") Integer type);
    
    /**
     * 查询租户的菜单列表
     * @param tenantId 租户ID
     * @return 菜单列表
     */
    List<SysMenu> selectMenusByTenantId(@Param("tenantId") Long tenantId);
    
    /**
     * 查询树形菜单结构
     * @param parentId 父菜单ID
     * @return 菜单列表（包含子菜单）
     */
    List<SysMenu> selectTreeMenu(@Param("parentId") Long parentId);
    
    /**
     * 查询角色的菜单权限
     * @param roleId 角色ID
     * @return 菜单列表
     */
    List<SysMenu> selectMenusByRoleId(@Param("roleId") Long roleId);
}