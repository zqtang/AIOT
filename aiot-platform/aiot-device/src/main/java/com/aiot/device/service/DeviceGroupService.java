package com.aiot.device.service;

import com.aiot.device.dto.*;
import com.aiot.device.common.core.page.PageResult;
import java.util.List;

/**
 * 设备分组服务接口
 * 定义设备分组管理业务逻辑
 */
public interface DeviceGroupService {

    /**
     * 创建设备分组
     * @param dto 创建设备分组请求
     * @return 分组ID
     */
    Long createDeviceGroup(DeviceGroupCreateDTO dto);

    /**
     * 更新设备分组
     * @param dto 更新设备分组请求
     */
    void updateDeviceGroup(DeviceGroupUpdateDTO dto);

    /**
     * 删除设备分组
     * @param id 分组ID
     */
    void deleteDeviceGroup(Long id);

    /**
     * 获取设备分组详情
     * @param id 分组ID
     * @return 设备分组详情
     */
    DeviceGroupDetailDTO getDeviceGroup(Long id);

    /**
     * 查询设备分组列表
     * @return 设备分组列表
     */
    List<DeviceGroupDetailDTO> listDeviceGroups();

    /**
     * 根据父分组查询子分组列表
     * @param parentId 父分组ID
     * @return 子分组列表
     */
    List<DeviceGroupDetailDTO> listChildDeviceGroups(Long parentId);

    /**
     * 查询分组下的设备列表
     * @param id 分组ID
     * @return 设备列表
     */
    List<DeviceListDTO> listDevicesByGroup(Long id);

    /**
     * 检查分组编码是否存在
     * @param groupCode 分组编码
     * @return 是否存在
     */
    boolean checkGroupCodeExists(String groupCode);

    /**
     * 获取分组下的设备数量
     * @param id 分组ID
     * @return 设备数量
     */
    Integer getDeviceCountByGroup(Long id);
}