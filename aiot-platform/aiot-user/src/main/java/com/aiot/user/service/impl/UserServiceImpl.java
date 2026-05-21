package com.aiot.user.service.impl;

import com.aiot.user.dto.UserCreateDTO;
import com.aiot.user.dto.UserDetailDTO;
import com.aiot.user.dto.UserLoginDTO;
import com.aiot.user.entity.SysRole;
import com.aiot.user.entity.SysUser;
import com.aiot.user.mapper.SysRoleMapper;
import com.aiot.user.mapper.SysUserMapper;
import com.aiot.user.service.UserService;
import com.aiot.common.core.exception.BusinessException;
import com.aiot.common.core.page.PageResult;
import com.aiot.common.security.service.JwtTokenService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 * 实现用户管理业务逻辑，包括登录验证、用户CRUD、密码管理等
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    
    /**
     * 登录失败最大次数
     */
    private static final int MAX_LOGIN_FAIL_COUNT = 5;
    
    /**
     * 账户锁定时长（分钟）
     */
    private static final int LOCK_DURATION_MINUTES = 15;
    
    @Override
    @Transactional
    public UserDetailDTO login(UserLoginDTO dto, String ipAddress) {
        // 根据用户名查询用户
        SysUser user = sysUserMapper.selectByUsername(dto.getUsername());
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        
        // 检查用户状态
        if (user.getStatus() != 1) {
            throw new BusinessException("用户已被禁用");
        }
        
        // 检查账户是否锁定
        if (user.getLockTime() != null && user.getLockTime().plusMinutes(LOCK_DURATION_MINUTES).isAfter(LocalDateTime.now())) {
            throw new BusinessException("账户已被锁定，请15分钟后再试");
        }
        
        // 验证密码
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            // 登录失败，更新失败次数
            int newFailCount = user.getLoginFailCount() + 1;
            user.setLoginFailCount(newFailCount);
            
            // 达到最大失败次数，锁定账户
            if (newFailCount >= MAX_LOGIN_FAIL_COUNT) {
                user.setLockTime(LocalDateTime.now());
            }
            
            sysUserMapper.updateById(user);
            
            int remainingAttempts = MAX_LOGIN_FAIL_COUNT - newFailCount;
            if (remainingAttempts > 0) {
                throw new BusinessException(String.format("密码错误，还剩%d次尝试机会", remainingAttempts));
            } else {
                throw new BusinessException("登录失败次数过多，账户已被锁定");
            }
        }
        
        // 登录成功，重置失败次数和锁定时间
        user.setLoginFailCount(0);
        user.setLockTime(null);
        user.setLastLoginTime(LocalDateTime.now());
        user.setLastLoginIp(ipAddress);
        sysUserMapper.updateById(user);
        
        // 生成JWT Token
        String token = jwtTokenService.generateToken(user.getId(), user.getTenantId(), user.getUsername());
        
        // 构建返回结果
        UserDetailDTO result = convertToDetailDTO(user);
        // 将Token存入ThreadLocal或返回给前端
        
        log.info("用户登录成功: {}", user.getUsername());
        return result;
    }
    
    @Override
    public void logout(Long userId) {
        // 可以在这里实现Token黑名单等逻辑
        log.info("用户登出: {}", userId);
    }
    
    @Override
    @Transactional
    public Long createUser(UserCreateDTO dto) {
        // 检查用户名是否已存在
        SysUser existingUser = sysUserMapper.selectByUsername(dto.getUsername());
        if (existingUser != null) {
            throw new BusinessException("用户名已存在");
        }
        
        // 创建用户实体
        SysUser user = new SysUser();
        user.setTenantId(dto.getTenantId());
        user.setUsername(dto.getUsername());
        // 密码加密
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setRoleId(dto.getRoleId());
        user.setStatus(dto.getStatus());
        user.setLoginFailCount(0);
        
        sysUserMapper.insert(user);
        log.info("创建用户成功: {}", user.getUsername());
        return user.getId();
    }
    
    @Override
    @Transactional
    public void updateUser(Long id, UserCreateDTO dto) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 如果用户名变更，检查新用户名是否已存在
        if (!user.getUsername().equals(dto.getUsername())) {
            SysUser existingUser = sysUserMapper.selectByUsername(dto.getUsername());
            if (existingUser != null && !existingUser.getId().equals(id)) {
                throw new BusinessException("用户名已存在");
            }
            user.setUsername(dto.getUsername());
        }
        
        // 如果密码变更，进行加密
        if (StringUtils.hasText(dto.getPassword())) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setRoleId(dto.getRoleId());
        user.setStatus(dto.getStatus());
        
        sysUserMapper.updateById(user);
        log.info("更新用户成功: {}", id);
    }
    
    @Override
    @Transactional
    public void deleteUser(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        sysUserMapper.deleteById(id);
        log.info("删除用户成功: {}", id);
    }
    
    @Override
    public UserDetailDTO getUser(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return convertToDetailDTO(user);
    }
    
    @Override
    public PageResult<UserDetailDTO> listUsers(String username, String realName, Integer status, Integer pageNum, Integer pageSize) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        IPage<SysUser> resultPage = sysUserMapper.selectUserPage(page, null, username, realName, status);
        
        List<UserDetailDTO> list = resultPage.getRecords().stream()
                .map(this::convertToDetailDTO)
                .collect(Collectors.toList());
        
        return PageResult.of(list, resultPage.getTotal(), Long.valueOf(pageNum), Long.valueOf(pageSize));
    }
    
    @Override
    @Transactional
    public void resetPassword(Long id, String newPassword) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        sysUserMapper.updateById(user);
        log.info("重置密码成功: {}", id);
    }
    
    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        user.setStatus(status);
        sysUserMapper.updateById(user);
        log.info("更新用户状态: {}, 状态: {}", id, status);
    }
    
    /**
     * 将用户实体转换为详情DTO
     */
    private UserDetailDTO convertToDetailDTO(SysUser user) {
        UserDetailDTO dto = new UserDetailDTO();
        dto.setId(user.getId());
        dto.setTenantId(user.getTenantId());
        dto.setUsername(user.getUsername());
        dto.setRealName(user.getRealName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setRoleId(user.getRoleId());
        dto.setStatus(user.getStatus());
        dto.setStatusText(user.getStatus() == 1 ? "启用" : "禁用");
        dto.setLastLoginTime(user.getLastLoginTime());
        dto.setLastLoginIp(user.getLastLoginIp());
        dto.setCreateTime(user.getCreateTime());
        dto.setUpdateTime(user.getUpdateTime());
        
        // 查询角色名称
        if (user.getRoleId() != null) {
            SysRole role = sysRoleMapper.selectById(user.getRoleId());
            if (role != null) {
                dto.setRoleName(role.getRoleName());
            }
        }
        
        return dto;
    }
}