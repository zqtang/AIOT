package com.aiot.user.service;

import com.aiot.user.dto.TenantCreateDTO;
import com.aiot.user.dto.TenantDetailDTO;
import com.aiot.user.entity.Tenant;

import java.util.List;

/**
 * 租户服务接口
 * 定义租户管理的业务逻辑
 */
public interface TenantService {

    /**
     * 创建租户
     *
     * @param dto 创建租户请求参数
     * @return 创建的租户ID
     */
    Long createTenant(TenantCreateDTO dto);

    /**
     * 更新租户信息
     *
     * @param id  租户ID
     * @param dto 更新租户请求参数
     * @return 是否成功
     */
    boolean updateTenant(Long id, TenantCreateDTO dto);

    /**
     * 删除租户
     *
     * @param id 租户ID
     * @return 是否成功
     */
    boolean deleteTenant(Long id);

    /**
     * 根据ID获取租户详情
     *
     * @param id 租户ID
     * @return 租户详情
     */
    TenantDetailDTO getTenantById(Long id);

    /**
     * 根据租户编码获取租户
     *
     * @param tenantCode 租户编码
     * @return 租户实体
     */
    Tenant getTenantByCode(String tenantCode);

    /**
     * 获取租户列表
     *
     * @return 租户详情列表
     */
    List<TenantDetailDTO> listTenants();

    /**
     * 更新租户状态
     *
     * @param id     租户ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateTenantStatus(Long id, Integer status);

    /**
     * 检查租户编码是否存在
     *
     * @param tenantCode 租户编码
     * @return 是否存在
     */
    boolean existsByTenantCode(String tenantCode);

    /**
     * 增加租户用户数量
     *
     * @param tenantId 租户ID
     * @return 是否成功
     */
    boolean incrementUserCount(Long tenantId);

    /**
     * 减少租户用户数量
     *
     * @param tenantId 租户ID
     * @return 是否成功
     */
    boolean decrementUserCount(Long tenantId);
}