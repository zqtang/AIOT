package com.aiot.device.service.impl;

import com.aiot.device.dto.*;
import com.aiot.device.entity.Device;
import com.aiot.device.entity.DeviceGroup;
import com.aiot.device.mapper.DeviceGroupMapper;
import com.aiot.device.mapper.DeviceMapper;
import com.aiot.device.common.core.result.ResultCode;
import com.aiot.device.common.core.exception.BusinessException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 设备分组服务实现类
 * 实现设备分组管理相关业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceGroupServiceImpl implements com.aiot.device.service.DeviceGroupService {

    private final DeviceGroupMapper deviceGroupMapper;
    private final DeviceMapper deviceMapper;

    /**
     * 创建设备分组
     * 验证分组编码唯一性
     * @param dto 创建设备分组请求
     * @return 分组ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDeviceGroup(DeviceGroupCreateDTO dto) {
        // 验证分组编码唯一性
        if (checkGroupCodeExists(dto.getGroupCode())) {
            throw new BusinessException(ResultCode.ERROR.getCode(), "分组编码已存在");
        }

        // 验证父分组是否存在（如果指定了父分组）
        if (dto.getParentId() != null) {
            DeviceGroup parentGroup = deviceGroupMapper.selectById(dto.getParentId());
            if (parentGroup == null) {
                throw new BusinessException(ResultCode.DEVICE_GROUP_NOT_FOUND);
            }
        }

        // 构建设备分组实体
        DeviceGroup group = new DeviceGroup();
        BeanUtils.copyProperties(dto, group);

        // 设置租户ID（实际应从上下文获取）
        group.setTenantId(1L);

        // 如果没有指定排序号，设置默认值
        if (group.getSortOrder() == null) {
            group.setSortOrder(0);
        }

        // 如果没有指定状态，设置默认值
        if (group.getStatus() == null) {
            group.setStatus(1); // 默认启用
        }

        // 设置创建时间
        group.setCreateTime(LocalDateTime.now());
        group.setUpdateTime(LocalDateTime.now());

        // 保存设备分组
        deviceGroupMapper.insert(group);

        log.info("创建设备分组成功，分组ID：{}，分组编码：{}", group.getId(), group.getGroupCode());
        return group.getId();
    }

    /**
     * 更新设备分组
     * 支持部分更新
     * @param dto 更新设备分组请求
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDeviceGroup(DeviceGroupUpdateDTO dto) {
        // 验证分组是否存在
        DeviceGroup group = deviceGroupMapper.selectById(dto.getId());
        if (group == null) {
            throw new BusinessException(ResultCode.DEVICE_GROUP_NOT_FOUND);
        }

        // 验证分组编码唯一性（如果修改了编码）
        if (StringUtils.hasText(dto.getGroupCode()) && !dto.getGroupCode().equals(group.getGroupCode())) {
            if (checkGroupCodeExists(dto.getGroupCode())) {
                throw new BusinessException(ResultCode.ERROR.getCode(), "分组编码已存在");
            }
        }

        // 防止将分组设置为自己的子分组
        if (dto.getParentId() != null && dto.getParentId().equals(dto.getId())) {
            throw new BusinessException(ResultCode.ERROR.getCode(), "不能将分组设置为自己的子分组");
        }

        // 验证父分组是否存在（如果指定了父分组）
        if (dto.getParentId() != null) {
            DeviceGroup parentGroup = deviceGroupMapper.selectById(dto.getParentId());
            if (parentGroup == null) {
                throw new BusinessException(ResultCode.DEVICE_GROUP_NOT_FOUND);
            }
        }

        // 更新分组信息（只更新非空字段）
        if (StringUtils.hasText(dto.getGroupName())) {
            group.setGroupName(dto.getGroupName());
        }
        if (StringUtils.hasText(dto.getGroupCode())) {
            group.setGroupCode(dto.getGroupCode());
        }
        if (dto.getParentId() != null) {
            group.setParentId(dto.getParentId());
        }
        if (dto.getDescription() != null) {
            group.setDescription(dto.getDescription());
        }
        if (dto.getSortOrder() != null) {
            group.setSortOrder(dto.getSortOrder());
        }
        if (dto.getStatus() != null) {
            group.setStatus(dto.getStatus());
        }

        group.setUpdateTime(LocalDateTime.now());
        deviceGroupMapper.updateById(group);

        log.info("更新设备分组成功，分组ID：{}", dto.getId());
    }

    /**
     * 删除设备分组
     * 如果分组下有设备，则不能删除
     * @param id 分组ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDeviceGroup(Long id) {
        // 验证分组是否存在
        DeviceGroup group = deviceGroupMapper.selectById(id);
        if (group == null) {
            throw new BusinessException(ResultCode.DEVICE_GROUP_NOT_FOUND);
        }

        // 检查分组下是否有设备
        Integer deviceCount = deviceMapper.countByGroupId(id);
        if (deviceCount > 0) {
            throw new BusinessException(ResultCode.ERROR.getCode(), "分组下存在设备，无法删除");
        }

        // 检查是否有子分组
        List<DeviceGroup> childGroups = deviceGroupMapper.selectByParentId(id);
        if (!childGroups.isEmpty()) {
            throw new BusinessException(ResultCode.ERROR.getCode(), "分组下存在子分组，无法删除");
        }

        // 删除分组
        deviceGroupMapper.deleteById(id);
        log.info("删除设备分组成功，分组ID：{}", id);
    }

    /**
     * 获取设备分组详情
     * @param id 分组ID
     * @return 设备分组详情
     */
    @Override
    public DeviceGroupDetailDTO getDeviceGroup(Long id) {
        DeviceGroup group = deviceGroupMapper.selectById(id);
        if (group == null) {
            throw new BusinessException(ResultCode.DEVICE_GROUP_NOT_FOUND);
        }

        DeviceGroupDetailDTO dto = new DeviceGroupDetailDTO();
        BeanUtils.copyProperties(group, dto);

        // 获取设备数量
        dto.setDeviceCount(getDeviceCountByGroup(id));

        return dto;
    }

    /**
     * 查询设备分组列表
     * @return 设备分组列表
     */
    @Override
    public List<DeviceGroupDetailDTO> listDeviceGroups() {
        // 获取租户ID（实际应从上下文获取）
        Long tenantId = 1L;

        LambdaQueryWrapper<DeviceGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DeviceGroup::getTenantId, tenantId);
        wrapper.orderByAsc(DeviceGroup::getSortOrder);
        wrapper.orderByDesc(DeviceGroup::getCreateTime);

        List<DeviceGroup> groups = deviceGroupMapper.selectList(wrapper);

        return groups.stream().map(group -> {
            DeviceGroupDetailDTO dto = new DeviceGroupDetailDTO();
            BeanUtils.copyProperties(group, dto);
            dto.setDeviceCount(getDeviceCountByGroup(group.getId()));
            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * 根据父分组查询子分组列表
     * @param parentId 父分组ID
     * @return 子分组列表
     */
    @Override
    public List<DeviceGroupDetailDTO> listChildDeviceGroups(Long parentId) {
        List<DeviceGroup> childGroups = deviceGroupMapper.selectByParentId(parentId);

        return childGroups.stream().map(group -> {
            DeviceGroupDetailDTO dto = new DeviceGroupDetailDTO();
            BeanUtils.copyProperties(group, dto);
            dto.setDeviceCount(getDeviceCountByGroup(group.getId()));
            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * 查询分组下的设备列表
     * @param id 分组ID
     * @return 设备列表
     */
    @Override
    public List<DeviceListDTO> listDevicesByGroup(Long id) {
        // 验证分组是否存在
        DeviceGroup group = deviceGroupMapper.selectById(id);
        if (group == null) {
            throw new BusinessException(ResultCode.DEVICE_GROUP_NOT_FOUND);
        }

        LambdaQueryWrapper<Device> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Device::getGroupId, id);
        wrapper.orderByDesc(Device::getCreateTime);

        List<Device> devices = deviceMapper.selectList(wrapper);

        return devices.stream().map(device -> {
            DeviceListDTO dto = new DeviceListDTO();
            BeanUtils.copyProperties(device, dto);
            dto.setGroupName(group.getGroupName());
            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * 检查分组编码是否存在
     * @param groupCode 分组编码
     * @return 是否存在
     */
    @Override
    public boolean checkGroupCodeExists(String groupCode) {
        // 获取租户ID（实际应从上下文获取）
        Long tenantId = 1L;
        DeviceGroup group = deviceGroupMapper.selectByGroupCode(groupCode, tenantId);
        return group != null;
    }

    /**
     * 获取分组下的设备数量
     * @param id 分组ID
     * @return 设备数量
     */
    @Override
    public Integer getDeviceCountByGroup(Long id) {
        return deviceMapper.countByGroupId(id);
    }
}