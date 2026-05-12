package com.aiot.common.core.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 统一响应结果封装类
 * 用于所有API接口的标准化返回
 * 统一响应格式：{code, message, data}
 *
 * @param <T> 响应数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 响应状态码
     * 200: 成功
     * 400: 请求参数错误
     * 401: 未授权/登录失效
     * 403: 权限不足
     * 404: 资源不存在
     * 500: 服务器内部错误
     */
    private Integer code;

    /**
     * 响应消息
     * 用于描述响应状态或错误原因
     */
    private String message;

    /**
     * 响应数据
     * 泛型类型，支持任意数据类型
     */
    private T data;

    /**
     * 时间戳
     * 响应时间，用于日志追踪
     */
    private Long timestamp;

    /**
     * 私有构造函数 - 强制使用静态工厂方法创建实例
     */
    private Result(Integer code, String message, T data, Long timestamp) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = timestamp;
    }

    /**
     * 返回成功响应（带数据）
     *
     * @param data 响应数据
     * @param <T>  数据类型
     * @return 成功响应结果
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data, System.currentTimeMillis());
    }

    /**
     * 返回成功响应（无数据）
     *
     * @param <T> 泛型类型
     * @return 成功响应结果
     */
    public static <T> Result<T> success() {
        return success(null);
    }

    /**
     * 返回成功响应（自定义消息）
     *
     * @param message 成功消息
     * @param <T>     泛型类型
     * @return 成功响应结果
     */
    public static <T> Result<T> success(String message) {
        return new Result<>(ResultCode.SUCCESS.getCode(), message, null, System.currentTimeMillis());
    }

    /**
     * 返回成功响应（自定义消息和数据）
     *
     * @param message 成功消息
     * @param data    响应数据
     * @param <T>     泛型类型
     * @return 成功响应结果
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), message, data, System.currentTimeMillis());
    }

    /**
     * 返回失败响应（使用默认错误码）
     *
     * @param <T> 泛型类型
     * @return 失败响应结果
     */
    public static <T> Result<T> error() {
        return new Result<>(ResultCode.INTERNAL_SERVER_ERROR.getCode(),
                ResultCode.INTERNAL_SERVER_ERROR.getMessage(), null, System.currentTimeMillis());
    }

    /**
     * 返回失败响应（自定义错误消息）
     *
     * @param message 错误消息
     * @param <T>     泛型类型
     * @return 失败响应结果
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(ResultCode.INTERNAL_SERVER_ERROR.getCode(), message, null, System.currentTimeMillis());
    }

    /**
     * 返回失败响应（自定义错误码和消息）
     *
     * @param code    错误码
     * @param message 错误消息
     * @param <T>     泛型类型
     * @return 失败响应结果
     */
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null, System.currentTimeMillis());
    }

    /**
     * 返回失败响应（使用ResultCode枚举）
     *
     * @param resultCode 结果码枚举
     * @param <T>        泛型类型
     * @return 失败响应结果
     */
    public static <T> Result<T> error(ResultCode resultCode) {
        return new Result<>(resultCode.getCode(), resultCode.getMessage(), null, System.currentTimeMillis());
    }

    /**
     * 返回失败响应（使用ResultCode和自定义消息）
     *
     * @param resultCode 结果码枚举
     * @param message    自定义错误消息
     * @param <T>        泛型类型
     * @return 失败响应结果
     */
    public static <T> Result<T> error(ResultCode resultCode, String message) {
        return new Result<>(resultCode.getCode(), message, null, System.currentTimeMillis());
    }

    /**
     * 判断响应是否成功
     *
     * @return true表示成功，false表示失败
     */
    public boolean isSuccess() {
        return ResultCode.SUCCESS.getCode().equals(this.code);
    }
}
