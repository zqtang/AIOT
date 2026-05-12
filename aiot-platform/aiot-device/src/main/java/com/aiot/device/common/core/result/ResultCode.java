package com.aiot.common.core.result;

import lombok.Getter;

/**
 * 响应状态码枚举
 * 定义系统统一的响应状态码
 */
@Getter
public enum ResultCode {

    /**
     * 成功
     */
    SUCCESS(200, "操作成功"),

    /**
     * 失败
     */
    ERROR(500, "操作失败"),

    /**
     * 参数校验失败
     */
    VALIDATE_ERROR(400, "参数校验失败"),

    /**
     * 未授权
     */
    UNAUTHORIZED(401, "未授权"),

    /**
     * 禁止访问
     */
    FORBIDDEN(403, "禁止访问"),

    /**
     * 资源不存在
     */
    NOT_FOUND(404, "资源不存在"),

    /**
     * 服务器内部错误
     */
    INTERNAL_ERROR(500, "服务器内部错误"),

    /**
     * 设备不存在
     */
    DEVICE_NOT_FOUND(1001, "设备不存在"),

    /**
     * 设备序列号已存在
     */
    DEVICE_SN_EXISTS(1002, "设备序列号已存在"),

    /**
     * 设备分组不存在
     */
    DEVICE_GROUP_NOT_FOUND(1003, "设备分组不存在"),

    /**
     * 设备状态无效
     */
    DEVICE_STATUS_INVALID(1004, "设备状态无效");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}