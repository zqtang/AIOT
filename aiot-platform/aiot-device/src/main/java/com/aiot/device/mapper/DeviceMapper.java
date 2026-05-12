package com.aiot.device.mapper;

import com.aiot.device.entity.Device;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 设备Mapper接口
 * 提供设备数据的数据库操作方法
 */
@Mapper
public interface DeviceMapper extends BaseMapper<Device> {

    /**
     * 分页查询设备列表
     * @param page 分页参数
     * @param tenantId 租户ID
     * @param deviceName 设备名称（模糊查询）
     * @param status 设备状态
     * @return 设备分页列表
     */
    IPage<Device> selectDevicePage(Page<Device> page,
                                   @Param("tenantId") Long tenantId,
                                   @Param("deviceName") String deviceName,
                                   @Param("status") Integer status);

    /**
     * 根据设备序列号查询设备
     * @param deviceSn 设备序列号
     * @param tenantId 租户ID
     * @return 设备信息
     */
    Device selectByDeviceSn(@Param("deviceSn") String deviceSn, @Param("tenantId") Long tenantId);

    /**
     * 查询分组下的设备数量
     * @param groupId 分组ID
     * @return 设备数量
     */
    Integer countByGroupId(@Param("groupId") Long groupId);
}