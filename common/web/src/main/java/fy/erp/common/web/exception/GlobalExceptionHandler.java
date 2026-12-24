package fy.erp.common.web.exception;

import fy.erp.common.core.exception.BaseException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler(fy.erp.common.core.exception.BaseException.class)
    public String handleException(BaseException baseException) {
//        log.error("业务异常: {}", baseException.getMessage(), baseException);
        return "An error occurred: " + baseException.getMessage();
    }

}
