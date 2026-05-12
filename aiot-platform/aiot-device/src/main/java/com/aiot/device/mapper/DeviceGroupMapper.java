package com.aiot.device.mapper;

import com.aiot.device.entity.DeviceGroup;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 设备分组Mapper接口
 * 提供设备分组数据的数据库操作方法
 */
@Mapper
public interface DeviceGroupMapper extends BaseMapper<DeviceGroup> {

    /**
     * 根据租户ID查询分组列表
     * @param tenantId 租户ID
     * @return 分组列表
     */
    List<DeviceGroup> selectByTenantId(@Param("tenantId") Long tenantId);

    /**
     * 根据分组编码查询分组
     * @param groupCode 分组编码
     * @param tenantId 租户ID
     * @return 分组信息
     */
    DeviceGroup selectByGroupCode(@Param("groupCode") String groupCode, @Param("tenantId") Long tenantId);

    /**
     * 查询子分组列表
     * @param parentId 父分组ID
     * @return 子分组列表
     */
    List<DeviceGroup> selectByParentId(@Param("parentId") Long parentId);
}