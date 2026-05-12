package com.aiot.user.service;

import com.aiot.user.dto.UserCreateDTO;
import com.aiot.user.dto.UserDetailDTO;
import com.aiot.user.dto.UserLoginDTO;
import com.aiot.common.core.page.PageResult;

/**
 * 用户服务接口
 * 定义用户管理业务逻辑
 */
public interface UserService {
    
    /**
     * 用户登录
     * @param dto 登录请求
     * @param ipAddress 登录IP
     * @return 用户详情（包含Token）
     */
    UserDetailDTO login(UserLoginDTO dto, String ipAddress);
    
    /**
     * 用户登出
     * @param userId 用户ID
     */
    void logout(Long userId);
    
    /**
     * 创建用户
     * @param dto 创建请求
     * @return 用户ID
     */
    Long createUser(UserCreateDTO dto);
    
    /**
     * 更新用户
     * @param id 用户ID
     * @param dto 更新请求
     */
    void updateUser(Long id, UserCreateDTO dto);
    
    /**
     * 删除用户
     * @param id 用户ID
     */
    void deleteUser(Long id);
    
    /**
     * 获取用户详情
     * @param id 用户ID
     * @return 用户详情
     */
    UserDetailDTO getUser(Long id);
    
    /**
     * 查询用户列表
     * @param username 用户名（模糊）
     * @param realName 真实姓名（模糊）
     * @param status 用户状态
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 用户分页列表
     */
    PageResult<UserDetailDTO> listUsers(String username, String realName, Integer status, Integer pageNum, Integer pageSize);
    
    /**
     * 重置用户密码
     * @param id 用户ID
     * @param newPassword 新密码
     */
    void resetPassword(Long id, String newPassword);
    
    /**
     * 更新用户状态
     * @param id 用户ID
     * @param status 状态
     */
    void updateStatus(Long id, Integer status);
}