package com.aiot.user.service.impl;

import com.aiot.user.dto.TenantCreateDTO;
import com.aiot.user.dto.TenantDetailDTO;
import com.aiot.user.entity.Tenant;
import com.aiot.user.mapper.TenantMapper;
import com.aiot.user.service.TenantService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 租户服务实现类
 * 实现租户管理的业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TenantServiceImpl implements TenantService {

    private final TenantMapper tenantMapper;

    /**
     * 租户类型名称映射
     */
    private static final String[] TENANT_TYPE_NAMES = {"", "平台租户", "企业租户", "个人租户"};

    /**
     * 租户状态名称映射
     */
    private static final String[] TENANT_STATUS_NAMES = {"禁用", "正常", "过期"};

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTenant(TenantCreateDTO dto) {
        if (existsByTenantCode(dto.getTenantCode())) {
            throw new RuntimeException("租户编码已存在");
        }

        Tenant tenant = new Tenant();
        tenant.setTenantCode(dto.getTenantCode());
        tenant.setTenantName(dto.getTenantName());
        tenant.setTenantType(dto.getTenantType() != null ? dto.getTenantType() : 2);
        tenant.setContactName(dto.getContactName());
        tenant.setContactPhone(dto.getContactPhone());
        tenant.setContactEmail(dto.getContactEmail());
        tenant.setAddress(dto.getAddress());
        tenant.setLogoUrl(dto.getLogoUrl());
        tenant.setStatus(1);
        tenant.setExpireStart(LocalDateTime.now().toString());
        tenant.setExpireEnd(dto.getExpireEnd());
        tenant.setUserLimit(dto.getUserLimit() != null ? dto.getUserLimit() : 100);
        tenant.setDeviceLimit(dto.getDeviceLimit() != null ? dto.getDeviceLimit() : 1000);
        tenant.setStorageLimit(dto.getStorageLimit() != null ? dto.getStorageLimit() : 10240L);
        tenant.setUserCount(0);
        tenant.setDeviceCount(0);
        tenant.setDescription(dto.getDescription());

        tenantMapper.insert(tenant);
        log.info("创建租户成功: {}", tenant.getTenantCode());
        return tenant.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateTenant(Long id, TenantCreateDTO dto) {
        Tenant tenant = tenantMapper.selectById(id);
        if (tenant == null) {
            throw new RuntimeException("租户不存在");
        }

        if (!tenant.getTenantCode().equals(dto.getTenantCode()) && existsByTenantCode(dto.getTenantCode())) {
            throw new RuntimeException("租户编码已存在");
        }

        LambdaUpdateWrapper<Tenant> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Tenant::getId, id)
                .set(Tenant::getTenantCode, dto.getTenantCode())
                .set(Tenant::getTenantName, dto.getTenantName())
                .set(dto.getTenantType() != null, Tenant::getTenantType, dto.getTenantType())
                .set(dto.getContactName() != null, Tenant::getContactName, dto.getContactName())
                .set(dto.getContactPhone() != null, Tenant::getContactPhone, dto.getContactPhone())
                .set(dto.getContactEmail() != null, Tenant::getContactEmail, dto.getContactEmail())
                .set(dto.getAddress() != null, Tenant::getAddress, dto.getAddress())
                .set(dto.getLogoUrl() != null, Tenant::getLogoUrl, dto.getLogoUrl())
                .set(dto.getExpireEnd() != null, Tenant::getExpireEnd, dto.getExpireEnd())
                .set(dto.getUserLimit() != null, Tenant::getUserLimit, dto.getUserLimit())
                .set(dto.getDeviceLimit() != null, Tenant::getDeviceLimit, dto.getDeviceLimit())
                .set(dto.getStorageLimit() != null, Tenant::getStorageLimit, dto.getStorageLimit())
                .set(dto.getDescription() != null, Tenant::getDescription, dto.getDescription())
                .set(Tenant::getUpdateTime, LocalDateTime.now());

        return tenantMapper.update(null, wrapper) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteTenant(Long id) {
        return tenantMapper.deleteById(id) > 0;
    }

    @Override
    public TenantDetailDTO getTenantById(Long id) {
        Tenant tenant = tenantMapper.selectById(id);
        if (tenant == null) {
            return null;
        }
        return convertToDetailDTO(tenant);
    }

    @Override
    public Tenant getTenantByCode(String tenantCode) {
        LambdaQueryWrapper<Tenant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Tenant::getTenantCode, tenantCode);
        return tenantMapper.selectOne(wrapper);
    }

    @Override
    public List<TenantDetailDTO> listTenants() {
        List<Tenant> tenants = tenantMapper.selectList(null);
        return tenants.stream().map(this::convertToDetailDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateTenantStatus(Long id, Integer status) {
        LambdaUpdateWrapper<Tenant> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Tenant::getId, id)
                .set(Tenant::getStatus, status)
                .set(Tenant::getUpdateTime, LocalDateTime.now());
        return tenantMapper.update(null, wrapper) > 0;
    }

    @Override
    public boolean existsByTenantCode(String tenantCode) {
        LambdaQueryWrapper<Tenant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Tenant::getTenantCode, tenantCode);
        return tenantMapper.selectCount(wrapper) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean incrementUserCount(Long tenantId) {
        LambdaUpdateWrapper<Tenant> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Tenant::getId, tenantId)
                .setSql("user_count = user_count + 1");
        return tenantMapper.update(null, wrapper) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean decrementUserCount(Long tenantId) {
        LambdaUpdateWrapper<Tenant> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Tenant::getId, tenantId)
                .setSql("user_count = user_count - 1")
                .apply("user_count > 0");
        return tenantMapper.update(null, wrapper) > 0;
    }

    /**
     * 将租户实体转换为详情DTO
     *
     * @param tenant 租户实体
     * @return 租户详情DTO
     */
    private TenantDetailDTO convertToDetailDTO(Tenant tenant) {
        TenantDetailDTO dto = new TenantDetailDTO();
        dto.setId(tenant.getId());
        dto.setTenantCode(tenant.getTenantCode());
        dto.setTenantName(tenant.getTenantName());
        dto.setTenantType(tenant.getTenantType());
        dto.setTenantTypeName(tenant.getTenantType() != null && tenant.getTenantType() < TENANT_TYPE_NAMES.length
                ? TENANT_TYPE_NAMES[tenant.getTenantType()] : "未知");
        dto.setContactName(tenant.getContactName());
        dto.setContactPhone(tenant.getContactPhone());
        dto.setContactEmail(tenant.getContactEmail());
        dto.setAddress(tenant.getAddress());
        dto.setLogoUrl(tenant.getLogoUrl());
        dto.setStatus(tenant.getStatus());
        dto.setStatusName(tenant.getStatus() != null && tenant.getStatus() < TENANT_STATUS_NAMES.length
                ? TENANT_STATUS_NAMES[tenant.getStatus()] : "未知");
        dto.setExpireStart(tenant.getExpireStart());
        dto.setExpireEnd(tenant.getExpireEnd());
        dto.setUserLimit(tenant.getUserLimit());
        dto.setDeviceLimit(tenant.getDeviceLimit());
        dto.setStorageLimit(tenant.getStorageLimit());
        dto.setUserCount(tenant.getUserCount());
        dto.setDeviceCount(tenant.getDeviceCount());
        dto.setDescription(tenant.getDescription());
        dto.setCreateTime(tenant.getCreateTime() != null ? tenant.getCreateTime().toString() : null);
        return dto;
    }
}