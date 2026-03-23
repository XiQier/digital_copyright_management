package com.qukuailian.drp.common.exception;

import com.qukuailian.drp.common.result.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理器。
 * 负责把不同类型的异常统一转换为 Result 结构，避免控制器中散落大量 try-catch。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理业务异常。
     * 把业务层主动抛出的错误码与消息稳定返回给前端。
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("BusinessException: code={}, msg={}", e.getCode(), e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }

    /**
     * 处理请求体校验失败异常。
     * 当前端提交的数据不满足注解校验规则时，会由这里统一生成参数错误响应。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .orElse(ErrorCode.PARAMS_ERROR.getMessage());
        log.warn("MethodArgumentNotValid: {}", msg);
        return Result.fail(ErrorCode.PARAMS_ERROR.getCode(), msg);
    }

    /**
     * 处理参数绑定异常。
     * 适用于表单参数、路径参数等绑定失败的场景。
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .orElse(ErrorCode.PARAMS_ERROR.getMessage());
        log.warn("BindException: {}", msg);
        return Result.fail(ErrorCode.PARAMS_ERROR.getCode(), msg);
    }

    /**
     * 处理非法参数异常。
     * 当代码中主动抛出 IllegalArgumentException 时，由这里统一转成友好的错误结果。
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Result<Void> handleIllegalArgument(IllegalArgumentException e) {
        String msg = e.getMessage();
        log.warn("IllegalArgumentException: {}", msg);
        return Result.fail(ErrorCode.PARAMS_ERROR.getCode(), msg);
    }

    /**
     * 处理资源不存在异常。
     * 当前端访问未定义的接口路径时，会返回统一的 404 风格响应。
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public Result<Void> handleNoResourceFound(NoResourceFoundException e) {
        String resourcePath = e.getResourcePath();
        log.warn("NoResourceFoundException: resource path={}", resourcePath);
        // 如果是 API 路径，返回 404 错误；如果是静态资源，返回更友好的错误信息
        if (resourcePath != null && resourcePath.startsWith("/api/")) {
            return Result.fail(ErrorCode.NOT_FOUND_ERROR.getCode(), "API endpoint not found: " + resourcePath);
        }
        return Result.fail(ErrorCode.NOT_FOUND_ERROR.getCode(), "Resource not found: " + resourcePath);
    }

    /**
     * 处理兜底异常。
     * 所有未被前面捕获的异常最终都会走到这里，避免栈信息直接暴露给前端。
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("Unhandled exception", e);
        return Result.fail(ErrorCode.SYSTEM_ERROR.getCode(), ErrorCode.SYSTEM_ERROR.getMessage());
    }
}
