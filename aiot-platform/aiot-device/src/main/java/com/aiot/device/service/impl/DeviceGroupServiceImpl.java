package com.aiot.device.service.impl;

import com.aiot.device.dto.*;
import com.aiot.device.entity.Device;
import com.aiot.device.entity.DeviceGroup;
import com.aiot.device.mapper.DeviceGroupMapper;
import com.aiot.device.mapper.DeviceMapper;
import com.aiot.common.core.result.ResultCode;
import com.aiot.device.common.core.exception.BusinessException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeviceGroupServiceImpl implements com.aiot.device.service.DeviceGroupService {

    private static final Logger log = LoggerFactory.getLogger(DeviceGroupServiceImpl.class);

    private final DeviceGroupMapper deviceGroupMapper;
    private final DeviceMapper deviceMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDeviceGroup(DeviceGroupCreateDTO dto) {
        if (checkGroupCodeExists(dto.getGroupCode())) {
            throw new BusinessException(ResultCode.DATA_ALREADY_EXISTS.getCode(), "分组编码已存在");
        }

        if (dto.getParentId() != null) {
            DeviceGroup parentGroup = deviceGroupMapper.selectById(dto.getParentId());
            if (parentGroup == null) {
                throw new BusinessException(ResultCode.DATA_NOT_FOUND.getCode(), "父分组不存在");
            }
        }

        DeviceGroup group = new DeviceGroup();
        BeanUtils.copyProperties(dto, group);
        group.setTenantId(1L);

        if (group.getSortOrder() == null) {
            group.setSortOrder(0);
        }

        if (group.getStatus() == null) {
            group.setStatus(1);
        }

        group.setCreateTime(LocalDateTime.now());
        group.setUpdateTime(LocalDateTime.now());

        deviceGroupMapper.insert(group);

        log.info("创建设备分组成功，分组ID：{}，分组编码：{}", group.getId(), group.getGroupCode());
        return group.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDeviceGroup(DeviceGroupUpdateDTO dto) {
        DeviceGroup group = deviceGroupMapper.selectById(dto.getId());
        if (group == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND.getCode(), "分组不存在");
        }

        if (StringUtils.hasText(dto.getGroupCode()) && !dto.getGroupCode().equals(group.getGroupCode())) {
            if (checkGroupCodeExists(dto.getGroupCode())) {
                throw new BusinessException(ResultCode.DATA_ALREADY_EXISTS.getCode(), "分组编码已存在");
            }
        }

        if (dto.getParentId() != null && dto.getParentId().equals(dto.getId())) {
            throw new BusinessException(ResultCode.PARAM_FORMAT_ERROR.getCode(), "不能将分组设置为自己的子分组");
        }

        if (dto.getParentId() != null) {
            DeviceGroup parentGroup = deviceGroupMapper.selectById(dto.getParentId());
            if (parentGroup == null) {
                throw new BusinessException(ResultCode.DATA_NOT_FOUND.getCode(), "父分组不存在");
            }
        }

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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDeviceGroup(Long id) {
        DeviceGroup group = deviceGroupMapper.selectById(id);
        if (group == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND.getCode(), "分组不存在");
        }

        Integer deviceCount = deviceMapper.countByGroupId(id);
        if (deviceCount > 0) {
            throw new BusinessException(ResultCode.DATA_DELETE_ERROR.getCode(), "分组下存在设备，无法删除");
        }

        List<DeviceGroup> childGroups = deviceGroupMapper.selectByParentId(id);
        if (!childGroups.isEmpty()) {
            throw new BusinessException(ResultCode.DATA_DELETE_ERROR.getCode(), "分组下存在子分组，无法删除");
        }

        deviceGroupMapper.deleteById(id);
        log.info("删除设备分组成功，分组ID：{}", id);
    }

    @Override
    public DeviceGroupDetailDTO getDeviceGroup(Long id) {
        DeviceGroup group = deviceGroupMapper.selectById(id);
        if (group == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND.getCode(), "分组不存在");
        }

        DeviceGroupDetailDTO dto = new DeviceGroupDetailDTO();
        BeanUtils.copyProperties(group, dto);
        dto.setDeviceCount(getDeviceCountByGroup(id));

        return dto;
    }

    @Override
    public List<DeviceGroupDetailDTO> listDeviceGroups() {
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

    @Override
    public List<DeviceListDTO> listDevicesByGroup(Long id) {
        DeviceGroup group = deviceGroupMapper.selectById(id);
        if (group == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND.getCode(), "分组不存在");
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

    @Override
    public boolean checkGroupCodeExists(String groupCode) {
        Long tenantId = 1L;
        DeviceGroup group = deviceGroupMapper.selectByGroupCode(groupCode, tenantId);
        return group != null;
    }

    @Override
    public Integer getDeviceCountByGroup(Long id) {
        return deviceMapper.countByGroupId(id);
    }
}