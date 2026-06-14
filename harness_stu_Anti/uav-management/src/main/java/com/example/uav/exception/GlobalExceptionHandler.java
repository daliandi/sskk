package com.example.uav.exception;

import com.example.uav.common.R;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器，统一处理业务异常和参数校验异常。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常。
     *
     * @param e 业务异常
     * @return 统一错误响应
     */
    @ExceptionHandler(BusinessException.class)
    public R<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常：{}", e.getMessage());
        return R.fail(e.getCode(), e.getMessage());
    }

    /**
     * 处理请求体参数校验异常（@RequestBody + @Valid）。
     *
     * @param e 参数校验异常
     * @return 统一错误响应
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        String errorMsg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("参数校验失败：{}", errorMsg);
        return R.fail(400, errorMsg);
    }

    /**
     * 处理表单参数绑定校验异常（@ModelAttribute + @Valid）。
     *
     * @param e 绑定异常
     * @return 统一错误响应
     */
    @ExceptionHandler(BindException.class)
    public R<Void> handleBindException(BindException e) {
        String errorMsg = e.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("参数绑定失败：{}", errorMsg);
        return R.fail(400, errorMsg);
    }

    /**
     * 处理 JWT Token 已过期异常。
     *
     * @param e JWT 过期异常
     * @return 统一错误响应
     */
    @ExceptionHandler(ExpiredJwtException.class)
    public R<Void> handleExpiredJwtException(ExpiredJwtException e) {
        log.warn("JWT Token 已过期：{}", e.getMessage());
        return R.fail(401, "Token 已过期，请重新登录");
    }

    /**
     * 处理不支持的 JWT Token 异常。
     *
     * @param e 不支持的 JWT 异常
     * @return 统一错误响应
     */
    @ExceptionHandler(UnsupportedJwtException.class)
    public R<Void> handleUnsupportedJwtException(UnsupportedJwtException e) {
        log.warn("不支持的 JWT Token：{}", e.getMessage());
        return R.fail(401, "不支持的 Token 格式");
    }

    /**
     * 处理未预期的系统异常。
     *
     * @param e 异常
     * @return 统一错误响应
     */
    @ExceptionHandler(Exception.class)
    public R<Void> handleException(Exception e) {
        log.error("系统异常：", e);
        return R.fail("系统异常，请联系管理员");
    }
}
