package fy.erp.common.web.exception;


import fy.erp.common.core.enums.ResultEnum;
import fy.erp.common.core.exception.BaseException;
import fy.erp.common.core.exception.ErrorInfo;
import fy.erp.common.core.result.Result;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;

@Slf4j
@RestControllerAdvice
@Configuration
public class GlobalExceptionHandler {



    @ExceptionHandler(fy.erp.common.core.exception.BaseException.class)
    public Result<ErrorInfo> handleBaseException(BaseException baseException, HttpServletRequest request) {
        log.error("业务异常:{}",baseException.getMessage(),baseException);
        //TODO业务异常处理执行回滚sql
        if(baseException.isRollback()){
            //执行回滚sql
        }
        return Result.error(ResultEnum.ERROR_SERVICE.getCode(),ResultEnum.ERROR_SERVICE.getMessage(),
                new ErrorInfo(OffsetDateTime.now(),request.getRequestURI(),ResultEnum.ERROR_SERVICE.getMessage(),baseException.getMessage()
                ));
    }


    @ExceptionHandler(Exception.class)
    public Result<ErrorInfo> handleUnknownException(Exception e, HttpServletRequest request) {
        log.error("{}:{},路径:{}",ResultEnum.ERROR.getMessage(), e.getMessage(),request.getRequestURI(),e);
        return
                Result.error(ResultEnum.ERROR.getCode(),ResultEnum.ERROR.getMessage(),
                    new ErrorInfo(OffsetDateTime.now(),request.getRequestURI(),ResultEnum.ERROR.getMessage(),e.getMessage()
                ));
    }



}
