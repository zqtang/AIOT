package com.aiot.user.mapper;

import com.aiot.user.entity.SysUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户Mapper接口
 * 提供用户数据的数据库操作方法
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    
    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户实体
     */
    SysUser selectByUsername(@Param("username") String username);
    
    /**
     * 分页查询用户列表
     * @param page 分页参数
     * @param tenantId 租户ID
     * @param username 用户名（模糊查询）
     * @param realName 真实姓名（模糊查询）
     * @param status 用户状态
     * @return 用户分页列表
     */
    IPage<SysUser> selectUserPage(Page<SysUser> page,
                                   @Param("tenantId") Long tenantId,
                                   @Param("username") String username,
                                   @Param("realName") String realName,
                                   @Param("status") Integer status);
    
    /**
     * 根据租户ID统计用户数量
     * @param tenantId 租户ID
     * @return 用户数量
     */
    Integer countByTenantId(@Param("tenantId") Long tenantId);
}