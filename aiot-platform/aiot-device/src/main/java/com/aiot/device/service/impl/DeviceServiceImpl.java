package com.aiot.device.service.impl;

import com.aiot.device.dto.*;
import com.aiot.device.entity.Device;
import com.aiot.device.entity.DeviceGroup;
import com.aiot.device.mapper.DeviceGroupMapper;
import com.aiot.device.mapper.DeviceMapper;
import com.aiot.common.core.result.ResultCode;
import com.aiot.common.core.page.PageResult;
import com.aiot.device.common.core.exception.BusinessException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeviceServiceImpl implements com.aiot.device.service.DeviceService {

    private static final Logger log = LoggerFactory.getLogger(DeviceServiceImpl.class);

    private final DeviceMapper deviceMapper;
    private final DeviceGroupMapper deviceGroupMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDevice(DeviceCreateDTO dto) {
        if (checkDeviceSnExists(dto.getDeviceSn())) {
            throw new BusinessException(ResultCode.DATA_ALREADY_EXISTS.getCode(), "设备序列号已存在");
        }

        if (dto.getGroupId() != null) {
            DeviceGroup group = deviceGroupMapper.selectById(dto.getGroupId());
            if (group == null) {
                throw new BusinessException(ResultCode.DATA_NOT_FOUND.getCode(), "设备分组不存在");
            }
        }

        Device device = new Device();
        BeanUtils.copyProperties(dto, device);
        device.setTenantId(1L);
        device.setStatus(0);
        device.setAccessToken(generateAccessToken());
        device.setCreateTime(LocalDateTime.now());
        device.setUpdateTime(LocalDateTime.now());

        deviceMapper.insert(device);

        log.info("创建设备成功，设备ID：{}，设备序列号：{}", device.getId(), device.getDeviceSn());
        return device.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDevice(DeviceUpdateDTO dto) {
        Device device = deviceMapper.selectById(dto.getId());
        if (device == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND.getCode(), "设备不存在");
        }

        if (StringUtils.hasText(dto.getDeviceSn()) && !dto.getDeviceSn().equals(device.getDeviceSn())) {
            if (checkDeviceSnExists(dto.getDeviceSn())) {
                throw new BusinessException(ResultCode.DATA_ALREADY_EXISTS.getCode(), "设备序列号已存在");
            }
        }

        if (dto.getGroupId() != null) {
            DeviceGroup group = deviceGroupMapper.selectById(dto.getGroupId());
            if (group == null) {
                throw new BusinessException(ResultCode.DATA_NOT_FOUND.getCode(), "设备分组不存在");
            }
        }

        if (StringUtils.hasText(dto.getDeviceName())) {
            device.setDeviceName(dto.getDeviceName());
        }
        if (StringUtils.hasText(dto.getDeviceType())) {
            device.setDeviceType(dto.getDeviceType());
        }
        if (StringUtils.hasText(dto.getProtocolType())) {
            device.setProtocolType(dto.getProtocolType());
        }
        if (StringUtils.hasText(dto.getDeviceSn())) {
            device.setDeviceSn(dto.getDeviceSn());
        }
        if (dto.getGroupId() != null) {
            device.setGroupId(dto.getGroupId());
        }
        if (dto.getStatus() != null) {
            if (!isValidDeviceStatus(dto.getStatus())) {
                throw new BusinessException(ResultCode.DEVICE_STATUS_ERROR.getCode(), ResultCode.DEVICE_STATUS_ERROR.getMessage());
            }
            device.setStatus(dto.getStatus());
        }
        if (dto.getTags() != null) {
            device.setTags(dto.getTags());
        }
        if (dto.getAttributes() != null) {
            device.setAttributes(dto.getAttributes());
        }
        if (dto.getIpAddress() != null) {
            device.setIpAddress(dto.getIpAddress());
        }
        if (dto.getFirmwareVersion() != null) {
            device.setFirmwareVersion(dto.getFirmwareVersion());
        }
        if (dto.getDescription() != null) {
            device.setDescription(dto.getDescription());
        }

        device.setUpdateTime(LocalDateTime.now());
        deviceMapper.updateById(device);

        log.info("更新设备成功，设备ID：{}", dto.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDevice(Long id) {
        Device device = deviceMapper.selectById(id);
        if (device == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND.getCode(), "设备不存在");
        }

        deviceMapper.deleteById(id);
        log.info("删除设备成功，设备ID：{}", id);
    }

    @Override
    public DeviceDetailDTO getDevice(Long id) {
        Device device = deviceMapper.selectById(id);
        if (device == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND.getCode(), "设备不存在");
        }

        DeviceDetailDTO dto = new DeviceDetailDTO();
        BeanUtils.copyProperties(device, dto);

        if (device.getGroupId() != null) {
            DeviceGroup group = deviceGroupMapper.selectById(device.getGroupId());
            if (group != null) {
                dto.setGroupName(group.getGroupName());
            }
        }

        return dto;
    }

    @Override
    public PageResult<DeviceListDTO> listDevices(String deviceName, Integer status, Integer pageNum, Integer pageSize) {
        Long tenantId = 1L;
        Page<Device> page = new Page<>(pageNum, pageSize);
        IPage<Device> devicePage = deviceMapper.selectDevicePage(page, tenantId, deviceName, status);

        List<DeviceListDTO> dtoList = devicePage.getRecords().stream().map(device -> {
            DeviceListDTO dto = new DeviceListDTO();
            BeanUtils.copyProperties(device, dto);

            if (device.getGroupId() != null) {
                DeviceGroup group = deviceGroupMapper.selectById(device.getGroupId());
                if (group != null) {
                    dto.setGroupName(group.getGroupName());
                }
            }
            return dto;
        }).collect(Collectors.toList());

        return PageResult.of(dtoList, devicePage.getTotal(), Long.valueOf(pageNum), Long.valueOf(pageSize));
    }

    @Override
    public List<DeviceListDTO> listDevicesByGroup(Long groupId) {
        DeviceGroup group = deviceGroupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND.getCode(), "设备分组不存在");
        }

        LambdaQueryWrapper<Device> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Device::getGroupId, groupId);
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
    @Transactional(rollbackFor = Exception.class)
    public String resetCredentials(Long id) {
        Device device = deviceMapper.selectById(id);
        if (device == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND.getCode(), "设备不存在");
        }

        String newToken = generateAccessToken();
        device.setAccessToken(newToken);
        device.setUpdateTime(LocalDateTime.now());

        deviceMapper.updateById(device);

        log.info("重置设备凭证成功，设备ID：{}", id);
        return newToken;
    }

    @Override
    public void updateDeviceStatus(Long id, Integer status) {
        Device device = deviceMapper.selectById(id);
        if (device == null) {
            throw new BusinessException(ResultCode.DATA_NOT_FOUND.getCode(), "设备不存在");
        }

        if (!isValidDeviceStatus(status)) {
            throw new BusinessException(ResultCode.DEVICE_STATUS_ERROR.getCode(), ResultCode.DEVICE_STATUS_ERROR.getMessage());
        }

        device.setStatus(status);

        if (status == 1) {
            device.setLastActiveTime(LocalDateTime.now());
        }

        device.setUpdateTime(LocalDateTime.now());
        deviceMapper.updateById(device);

        log.info("更新设备状态成功，设备ID：{}，新状态：{}", id, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateDeviceStatus(List<Long> ids, Integer status) {
        if (!isValidDeviceStatus(status)) {
            throw new BusinessException(ResultCode.DEVICE_STATUS_ERROR.getCode(), ResultCode.DEVICE_STATUS_ERROR.getMessage());
        }

        for (Long id : ids) {
            Device device = deviceMapper.selectById(id);
            if (device != null) {
                device.setStatus(status);
                if (status == 1) {
                    device.setLastActiveTime(LocalDateTime.now());
                }
                device.setUpdateTime(LocalDateTime.now());
                deviceMapper.updateById(device);
            }
        }

        log.info("批量更新设备状态成功，数量：{}，新状态：{}", ids.size(), status);
    }

    @Override
    public boolean checkDeviceSnExists(String deviceSn) {
        Long tenantId = 1L;
        Device device = deviceMapper.selectByDeviceSn(deviceSn, tenantId);
        return device != null;
    }

    private String generateAccessToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private boolean isValidDeviceStatus(Integer status) {
        return status != null && (status == 0 || status == 1 || status == 2);
    }
}