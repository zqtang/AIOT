package com.aiot.device.service.impl;

import com.aiot.device.dto.*;
import com.aiot.device.entity.Device;
import com.aiot.device.entity.DeviceGroup;
import com.aiot.device.mapper.DeviceGroupMapper;
import com.aiot.device.mapper.DeviceMapper;
import com.aiot.device.common.core.page.PageResult;
import com.aiot.device.common.core.result.ResultCode;
import com.aiot.device.common.core.exception.BusinessException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 设备服务实现类
 * 实现设备管理相关业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceServiceImpl implements com.aiot.device.service.DeviceService {

    private final DeviceMapper deviceMapper;
    private final DeviceGroupMapper deviceGroupMapper;

    /**
     * 创建设备
     * 验证设备序列号唯一性，生成访问凭证
     * @param dto 创建设备请求
     * @return 设备ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDevice(DeviceCreateDTO dto) {
        // 验证设备序列号唯一性
        if (checkDeviceSnExists(dto.getDeviceSn())) {
            throw new BusinessException(ResultCode.DEVICE_SN_EXISTS);
        }

        // 验证分组是否存在（如果指定了分组）
        if (dto.getGroupId() != null) {
            DeviceGroup group = deviceGroupMapper.selectById(dto.getGroupId());
            if (group == null) {
                throw new BusinessException(ResultCode.DEVICE_GROUP_NOT_FOUND);
            }
        }

        // 构建设备实体
        Device device = new Device();
        BeanUtils.copyProperties(dto, device);

        // 设置租户ID（实际应从上下文获取）
        device.setTenantId(1L);

        // 初始化设备状态为离线
        device.setStatus(0);

        // 生成访问凭证
        device.setAccessToken(generateAccessToken());

        // 设置创建时间
        device.setCreateTime(LocalDateTime.now());
        device.setUpdateTime(LocalDateTime.now());

        // 保存设备
        deviceMapper.insert(device);

        log.info("创建设备成功，设备ID：{}，设备序列号：{}", device.getId(), device.getDeviceSn());
        return device.getId();
    }

    /**
     * 更新设备
     * 支持部分更新，只更新非空字段
     * @param dto 更新设备请求
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDevice(DeviceUpdateDTO dto) {
        // 验证设备是否存在
        Device device = deviceMapper.selectById(dto.getId());
        if (device == null) {
            throw new BusinessException(ResultCode.DEVICE_NOT_FOUND);
        }

        // 验证设备序列号唯一性（如果修改了序列号）
        if (StringUtils.hasText(dto.getDeviceSn()) && !dto.getDeviceSn().equals(device.getDeviceSn())) {
            if (checkDeviceSnExists(dto.getDeviceSn())) {
                throw new BusinessException(ResultCode.DEVICE_SN_EXISTS);
            }
        }

        // 验证分组是否存在（如果指定了分组）
        if (dto.getGroupId() != null) {
            DeviceGroup group = deviceGroupMapper.selectById(dto.getGroupId());
            if (group == null) {
                throw new BusinessException(ResultCode.DEVICE_GROUP_NOT_FOUND);
            }
        }

        // 更新设备信息（只更新非空字段）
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
            // 验证设备状态值是否有效
            if (!isValidDeviceStatus(dto.getStatus())) {
                throw new BusinessException(ResultCode.DEVICE_STATUS_INVALID);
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

    /**
     * 删除设备
     * @param id 设备ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDevice(Long id) {
        // 验证设备是否存在
        Device device = deviceMapper.selectById(id);
        if (device == null) {
            throw new BusinessException(ResultCode.DEVICE_NOT_FOUND);
        }

        // 删除设备
        deviceMapper.deleteById(id);
        log.info("删除设备成功，设备ID：{}", id);
    }

    /**
     * 获取设备详情
     * @param id 设备ID
     * @return 设备详情
     */
    @Override
    public DeviceDetailDTO getDevice(Long id) {
        Device device = deviceMapper.selectById(id);
        if (device == null) {
            throw new BusinessException(ResultCode.DEVICE_NOT_FOUND);
        }

        DeviceDetailDTO dto = new DeviceDetailDTO();
        BeanUtils.copyProperties(device, dto);

        // 获取分组名称
        if (device.getGroupId() != null) {
            DeviceGroup group = deviceGroupMapper.selectById(device.getGroupId());
            if (group != null) {
                dto.setGroupName(group.getGroupName());
            }
        }

        return dto;
    }

    /**
     * 查询设备列表
     * 支持分页、名称模糊搜索、状态过滤
     * @param deviceName 设备名称
     * @param status 设备状态
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 设备分页列表
     */
    @Override
    public PageResult<DeviceListDTO> listDevices(String deviceName, Integer status, Integer pageNum, Integer pageSize) {
        // 获取租户ID（实际应从上下文获取）
        Long tenantId = 1L;

        // 构建分页对象
        Page<Device> page = new Page<>(pageNum, pageSize);

        // 分页查询
        IPage<Device> devicePage = deviceMapper.selectDevicePage(page, tenantId, deviceName, status);

        // 转换结果
        List<DeviceListDTO> dtoList = devicePage.getRecords().stream().map(device -> {
            DeviceListDTO dto = new DeviceListDTO();
            BeanUtils.copyProperties(device, dto);

            // 获取分组名称
            if (device.getGroupId() != null) {
                DeviceGroup group = deviceGroupMapper.selectById(device.getGroupId());
                if (group != null) {
                    dto.setGroupName(group.getGroupName());
                }
            }
            return dto;
        }).collect(Collectors.toList());

        return PageResult.of(dtoList, devicePage.getTotal(), pageNum, pageSize);
    }

    /**
     * 根据设备分组查询设备列表
     * @param groupId 分组ID
     * @return 设备列表
     */
    @Override
    public List<DeviceListDTO> listDevicesByGroup(Long groupId) {
        // 验证分组是否存在
        DeviceGroup group = deviceGroupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.DEVICE_GROUP_NOT_FOUND);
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

    /**
     * 重置设备凭证
     * 生成新的访问令牌
     * @param id 设备ID
     * @return 新凭证
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String resetCredentials(Long id) {
        Device device = deviceMapper.selectById(id);
        if (device == null) {
            throw new BusinessException(ResultCode.DEVICE_NOT_FOUND);
        }

        // 生成新的访问凭证
        String newToken = generateAccessToken();
        device.setAccessToken(newToken);
        device.setUpdateTime(LocalDateTime.now());

        deviceMapper.updateById(device);

        log.info("重置设备凭证成功，设备ID：{}", id);
        return newToken;
    }

    /**
     * 更新设备状态
     * 用于设备上线、下线、禁用等状态变更
     * @param id 设备ID
     * @param status 新状态
     */
    @Override
    public void updateDeviceStatus(Long id, Integer status) {
        // 验证设备是否存在
        Device device = deviceMapper.selectById(id);
        if (device == null) {
            throw new BusinessException(ResultCode.DEVICE_NOT_FOUND);
        }

        // 验证状态值是否有效
        if (!isValidDeviceStatus(status)) {
            throw new BusinessException(ResultCode.DEVICE_STATUS_INVALID);
        }

        device.setStatus(status);

        // 如果是上线状态，更新最后活跃时间
        if (status == 1) {
            device.setLastActiveTime(LocalDateTime.now());
        }

        device.setUpdateTime(LocalDateTime.now());
        deviceMapper.updateById(device);

        log.info("更新设备状态成功，设备ID：{}，新状态：{}", id, status);
    }

    /**
     * 批量更新设备状态
     * @param ids 设备ID列表
     * @param status 新状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateDeviceStatus(List<Long> ids, Integer status) {
        // 验证状态值是否有效
        if (!isValidDeviceStatus(status)) {
            throw new BusinessException(ResultCode.DEVICE_STATUS_INVALID);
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

    /**
     * 检查设备序列号是否存在
     * @param deviceSn 设备序列号
     * @return 是否存在
     */
    @Override
    public boolean checkDeviceSnExists(String deviceSn) {
        // 获取租户ID（实际应从上下文获取）
        Long tenantId = 1L;
        Device device = deviceMapper.selectByDeviceSn(deviceSn, tenantId);
        return device != null;
    }

    /**
     * 生成访问凭证
     * 使用UUID生成唯一的访问令牌
     * @return 访问凭证
     */
    private String generateAccessToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 验证设备状态值是否有效
     * @param status 状态值
     * @return 是否有效
     */
    private boolean isValidDeviceStatus(Integer status) {
        return status != null && (status == 0 || status == 1 || status == 2);
    }
}