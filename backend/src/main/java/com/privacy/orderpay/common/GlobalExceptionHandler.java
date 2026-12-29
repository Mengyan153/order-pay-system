package com.privacy.orderpay.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public ApiResponse<Void> business(BusinessException e) {
        return ApiResponse.fail(e.getMessage());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, BindException.class,
            MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public ApiResponse<Void> invalidParameters() {
        return ApiResponse.fail("参数格式不正确，请检查后重新提交");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ApiResponse<Void> missing() {
        return ApiResponse.fail("接口不存在，请检查服务版本");
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> unexpected(Exception e) {
        log.error("请求失败，异常类型 {}", e.getClass().getName());
        return ApiResponse.fail("服务暂时不可用，请稍后重试");
    }
}
