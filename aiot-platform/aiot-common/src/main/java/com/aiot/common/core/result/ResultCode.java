package com.aiot.common.core.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 结果码枚举类
 * 定义系统常用的响应状态码和消息
 * 统一管理便于维护和前后端约定
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    /**
     * 成功响应
     */
    SUCCESS(200, "操作成功"),

    /**
     * 请求参数错误
     */
    BAD_REQUEST(400, "请求参数错误"),

    /**
     * 未授权/登录失效
     */
    UNAUTHORIZED(401, "未授权，请登录"),

    /**
     * 权限不足
     */
    FORBIDDEN(403, "权限不足，无法访问"),

    /**
     * 资源不存在
     */
    NOT_FOUND(404, "资源不存在"),

    /**
     * 请求方法不支持
     */
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),

    /**
     * 请求超时
     */
    REQUEST_TIMEOUT(408, "请求超时"),

    /**
     * 服务器内部错误
     */
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),

    /**
     * 服务不可用
     */
    SERVICE_UNAVAILABLE(503, "服务不可用，请稍后重试"),

    /**
     * 数据不存在
     */
    DATA_NOT_FOUND(1001, "数据不存在"),

    /**
     * 数据已存在
     */
    DATA_ALREADY_EXISTS(1002, "数据已存在"),

    /**
     * 数据保存失败
     */
    DATA_SAVE_ERROR(1003, "数据保存失败"),

    /**
     * 数据删除失败
     */
    DATA_DELETE_ERROR(1004, "数据删除失败"),

    /**
     * 数据更新失败
     */
    DATA_UPDATE_ERROR(1005, "数据更新失败"),

    /**
     * 参数校验失败
     */
    VALIDATION_ERROR(2001, "参数校验失败"),

    /**
     * 必填参数为空
     */
    PARAM_REQUIRED(2002, "必填参数不能为空"),

    /**
     * 参数格式错误
     */
    PARAM_FORMAT_ERROR(2003, "参数格式错误"),

    /**
     * 参数绑定失败
     */
    PARAM_BINDING_ERROR(2004, "参数绑定失败"),

    /**
     * 登录失败
     */
    LOGIN_ERROR(3001, "登录失败，用户名或密码错误"),

    /**
     * 账户已被禁用
     */
    ACCOUNT_DISABLED(3002, "账户已被禁用"),

    /**
     * 令牌生成失败
     */
    TOKEN_CREATE_ERROR(3003, "令牌生成失败"),

    /**
     * 令牌无效
     */
    TOKEN_INVALID(3004, "令牌无效"),

    /**
     * 令牌已过期
     */
    TOKEN_EXPIRED(3005, "令牌已过期，请重新登录"),

    /**
     * 刷新令牌失败
     */
    TOKEN_REFRESH_ERROR(3006, "刷新令牌失败"),

    /**
     * 权限校验失败
     */
    PERMISSION_DENIED(4001, "权限不足"),

    /**
     * 角色不存在
     */
    ROLE_NOT_FOUND(4002, "角色不存在"),

    /**
     * 设备不存在
     */
    DEVICE_NOT_FOUND(5001, "设备不存在"),

    /**
     * 设备已离线
     */
    DEVICE_OFFLINE(5002, "设备已离线"),

    /**
     * 设备类型不匹配
     */
    DEVICE_TYPE_MISMATCH(5003, "设备类型不匹配"),

    /**
     * 设备状态异常
     */
    DEVICE_STATUS_ERROR(5004, "设备状态异常"),

    /**
     * 规则不存在
     */
    RULE_NOT_FOUND(6001, "规则不存在"),

    /**
     * 规则已禁用
     */
    RULE_DISABLED(6002, "规则已禁用"),

    /**
     * 告警不存在
     */
    ALARM_NOT_FOUND(7001, "告警不存在"),

    /**
     * 告警已确认
     */
    ALARM_CONFIRMED(7002, "告警已确认"),

    /**
     * 仪表盘不存在
     */
    DASHBOARD_NOT_FOUND(8001, "仪表盘不存在");

    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 状态消息
     */
    private final String message;
}
