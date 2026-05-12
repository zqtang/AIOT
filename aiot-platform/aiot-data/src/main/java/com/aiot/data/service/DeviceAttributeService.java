package com.aiot.data.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 设备属性服务接口
 * 定义设备属性的查询、存储和管理操作
 * 设备属性是指设备的静态配置信息，如型号、厂商、安装位置等
 */
public interface DeviceAttributeService {

    /**
     * 获取设备属性
     * 根据设备ID查询设备的完整属性信息
     *
     * @param deviceId 设备唯一标识符
     * @return 设备属性映射
     */
    Map<String, String> getAttributes(String deviceId);

    /**
     * 获取指定属性值
     * 根据设备ID和属性名称获取单个属性值
     *
     * @param deviceId   设备唯一标识符
     * @param attributeName 属性名称
     * @return 属性值（如果不存在返回空）
     */
    Optional<String> getAttribute(String deviceId, String attributeName);

    /**
     * 保存设备属性
     * 保存或更新设备的单个属性
     *
     * @param deviceId   设备唯一标识符
     * @param attributeName  属性名称
     * @param attributeValue 属性值
     */
    void saveAttribute(String deviceId, String attributeName, String attributeValue);

    /**
     * 批量保存设备属性
     * 一次性保存或更新设备的多个属性
     *
     * @param deviceId   设备唯一标识符
     * @param attributes 属性映射
     */
    void saveAttributes(String deviceId, Map<String, String> attributes);

    /**
     * 删除设备属性
     * 删除设备的指定属性
     *
     * @param deviceId      设备唯一标识符
     * @param attributeName 属性名称
     */
    void deleteAttribute(String deviceId, String attributeName);

    /**
     * 批量删除设备属性
     *
     * @param deviceId       设备唯一标识符
     * @param attributeNames 属性名称列表
     */
    void deleteAttributes(String deviceId, List<String> attributeNames);

    /**
     * 清空设备所有属性
     *
     * @param deviceId 设备唯一标识符
     */
    void clearAttributes(String deviceId);

    /**
     * 检查属性是否存在
     *
     * @param deviceId      设备唯一标识符
     * @param attributeName 属性名称
     * @return true表示存在，false表示不存在
     */
    boolean hasAttribute(String deviceId, String attributeName);

    /**
     * 获取设备属性数量
     *
     * @param deviceId 设备唯一标识符
     * @return 属性数量
     */
    Long getAttributeCount(String deviceId);

    /**
     * 批量获取多设备属性
     *
     * @param deviceIds 设备ID列表
     * @return 各设备属性映射
     */
    Map<String, Map<String, String>> getAttributesBatch(List<String> deviceIds);
}