package com.aiot.common.core.exception;

import com.aiot.common.core.result.Result;
import com.aiot.common.core.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 统一捕获和处理所有业务异常
 * 返回标准化的错误响应
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常
     *
     * @param e    业务异常
     * @param request HTTP请求
     * @param <T>  响应数据类型
     * @return 错误响应结果
     */
    @ExceptionHandler(BusinessException.class)
    public <T> Result<T> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.error("业务异常 - 请求URL: {}, 错误信息: {}", request.getRequestURI(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理参数校验异常（@RequestBody参数校验）
     *
     * @param e    参数校验异常
     * @param request HTTP请求
     * @param <T>  响应数据类型
     * @return 错误响应结果
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public <T> Result<T> handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        String errorMessage = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.error("参数校验失败 - 请求URL: {}, 错误信息: {}", request.getRequestURI(), errorMessage);
        return Result.error(ResultCode.VALIDATION_ERROR.getCode(), errorMessage);
    }

    /**
     * 处理参数绑定异常（如@ModelAttribute参数绑定失败）
     *
     * @param e    参数绑定异常
     * @param request HTTP请求
     * @param <T>  响应数据类型
     * @return 错误响应结果
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public <T> Result<T> handleBindException(BindException e, HttpServletRequest request) {
        String errorMessage = e.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.error("参数绑定失败 - 请求URL: {}, 错误信息: {}", request.getRequestURI(), errorMessage);
        return Result.error(ResultCode.PARAM_BINDING_ERROR.getCode(), errorMessage);
    }

    /**
     * 处理约束违反异常（@Validated参数校验）
     *
     * @param e    约束违反异常
     * @param request HTTP请求
     * @param <T>  响应数据类型
     * @return 错误响应结果
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public <T> Result<T> handleConstraintViolationException(ConstraintViolationException e, HttpServletRequest request) {
        Set<ConstraintViolation<?>> violations = e.getConstraintViolations();
        String errorMessage = violations.stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
        log.error("约束校验失败 - 请求URL: {}, 错误信息: {}", request.getRequestURI(), errorMessage);
        return Result.error(ResultCode.VALIDATION_ERROR.getCode(), errorMessage);
    }

    /**
     * 处理缺少请求参数异常
     *
     * @param e    缺少请求参数异常
     * @param request HTTP请求
     * @param <T>  响应数据类型
     * @return 错误响应结果
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public <T> Result<T> handleMissingServletRequestParameterException(MissingServletRequestParameterException e, HttpServletRequest request) {
        String errorMessage = "缺少请求参数: " + e.getParameterName();
        log.error("缺少请求参数 - 请求URL: {}, 错误信息: {}", request.getRequestURI(), errorMessage);
        return Result.error(ResultCode.PARAM_REQUIRED.getCode(), errorMessage);
    }

    /**
     * 处理参数类型不匹配异常
     *
     * @param e    参数类型不匹配异常
     * @param request HTTP请求
     * @param <T>  响应数据类型
     * @return 错误响应结果
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public <T> Result<T> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        String errorMessage = "参数类型不匹配: " + e.getName();
        log.error("参数类型不匹配 - 请求URL: {}, 错误信息: {}", request.getRequestURI(), errorMessage);
        return Result.error(ResultCode.PARAM_FORMAT_ERROR.getCode(), errorMessage);
    }

    /**
     * 处理请求方法不支持异常
     *
     * @param e    请求方法不支持异常
     * @param request HTTP请求
     * @param <T>  响应数据类型
     * @return 错误响应结果
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public <T> Result<T> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        log.error("请求方法不支持 - 请求URL: {}, 支持的方法: {}", request.getRequestURI(), e.getSupportedMethods());
        return Result.error(ResultCode.METHOD_NOT_ALLOWED.getCode(), ResultCode.METHOD_NOT_ALLOWED.getMessage());
    }

    /**
     * 处理404资源不存在异常
     *
     * @param e    404异常
     * @param request HTTP请求
     * @param <T>  响应数据类型
     * @return 错误响应结果
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public <T> Result<T> handleNoHandlerFoundException(NoHandlerFoundException e, HttpServletRequest request) {
        log.error("资源不存在 - 请求URL: {}", request.getRequestURI());
        return Result.error(ResultCode.NOT_FOUND.getCode(), "请求的资源不存在");
    }

    /**
     * 处理所有未捕获的异常
     *
     * @param e    异常对象
     * @param request HTTP请求
     * @param <T>  响应数据类型
     * @return 错误响应结果
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public <T> Result<T> handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常 - 请求URL: {}, 异常信息: {}", request.getRequestURI(), e.getMessage(), e);
        return Result.error(ResultCode.INTERNAL_SERVER_ERROR.getCode(), "系统繁忙，请稍后重试");
    }

    /**
     * 处理运行时异常
     *
     * @param e    运行时异常
     * @param request HTTP请求
     * @param <T>  响应数据类型
     * @return 错误响应结果
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public <T> Result<T> handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        log.error("运行时异常 - 请求URL: {}, 异常信息: {}", request.getRequestURI(), e.getMessage(), e);
        return Result.error(ResultCode.INTERNAL_SERVER_ERROR.getCode(), "操作失败，请稍后重试");
    }
}
