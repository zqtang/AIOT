package com.aiot.device.service;

import com.aiot.device.dto.*;
import com.aiot.device.common.core.page.PageResult;
import java.util.List;

/**
 * 设备服务接口
 * 定义设备管理业务逻辑
 */
public interface DeviceService {

    /**
     * 创建设备
     * @param dto 创建设备请求
     * @return 设备ID
     */
    Long createDevice(DeviceCreateDTO dto);

    /**
     * 更新设备
     * @param dto 更新设备请求
     */
    void updateDevice(DeviceUpdateDTO dto);

    /**
     * 删除设备
     * @param id 设备ID
     */
    void deleteDevice(Long id);

    /**
     * 获取设备详情
     * @param id 设备ID
     * @return 设备详情
     */
    DeviceDetailDTO getDevice(Long id);

    /**
     * 查询设备列表
     * @param deviceName 设备名称
     * @param status 设备状态
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 设备分页列表
     */
    PageResult<DeviceListDTO> listDevices(String deviceName, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 根据设备分组查询设备列表
     * @param groupId 分组ID
     * @return 设备列表
     */
    List<DeviceListDTO> listDevicesByGroup(Long groupId);

    /**
     * 重置设备凭证
     * @param id 设备ID
     * @return 新凭证
     */
    String resetCredentials(Long id);

    /**
     * 更新设备状态
     * @param id 设备ID
     * @param status 新状态
     */
    void updateDeviceStatus(Long id, Integer status);

    /**
     * 批量更新设备状态
     * @param ids 设备ID列表
     * @param status 新状态
     */
    void batchUpdateDeviceStatus(List<Long> ids, Integer status);

    /**
     * 检查设备序列号是否存在
     * @param deviceSn 设备序列号
     * @return 是否存在
     */
    boolean checkDeviceSnExists(String deviceSn);
}