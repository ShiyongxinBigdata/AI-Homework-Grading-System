package com.ai.homework.common.exception;

import com.ai.homework.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import cn.dev33.satoken.exception.NotLoginException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotLoginException.class)
    public Result<String> handleNotLoginException(NotLoginException nle) {
        log.warn("用户未登录或Token无效: {}", nle.getMessage());
        return Result.error(401, "请先登录");
    }

    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        log.error("系统内部错误: ", e);
        return Result.error(500, "系统繁忙，请稍后重试");
    }
}

