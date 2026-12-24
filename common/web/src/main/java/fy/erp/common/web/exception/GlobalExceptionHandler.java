package fy.erp.common.web.exception;

import fy.erp.common.core.exception.BaseException;
import fy.erp.common.core.exception.ErrorInfo;
import fy.erp.common.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
@Configuration
public class GlobalExceptionHandler {



    @ExceptionHandler(fy.erp.common.core.exception.BaseException.class)
    public Result<?> handleBaseException(BaseException baseException) {
        log.error("业务异常:{}",baseException.getMessage(),baseException);
        return Result.error("业务异常");
    }


    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("服务器错误异常:{}",e.getMessage(),e);
        return Result.error("服务器错误异常");
    }

    @ExceptionHandler()
    public Result<?> handleUnknownException(Exception e) {
        log.error("服务器未知异常:{}",e.getMessage(),e);
        return Result.error("服务器未知异常");
    }
}
