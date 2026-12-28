package fy.erp.common.web.exception;


import fy.erp.common.core.enums.ResultEnum;
import fy.erp.common.core.exception.BaseException;
import fy.erp.common.core.exception.ErrorInfo;
import fy.erp.common.core.result.Result;
import fy.erp.common.core.utils.MessageUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageUtils messageUtils;


    @ExceptionHandler(fy.erp.common.core.exception.BaseException.class)
    public Result<ErrorInfo> handleBaseException(BaseException baseException, HttpServletRequest request) {
        log.error(messageUtils.getMessage("GlobalExceptionHandler.BaseException",baseException.getMessage()),baseException);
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
        String msg=messageUtils.getMessage(ResultEnum.ERROR.getMessage(),
                null,
                ResultEnum.ERROR.getMessage(),
                LocaleContextHolder.getLocale());
        log.error("请求路径:{},异常信息:{}，msg:{}",request.getRequestURI(), e.getMessage(), msg);

        return
                Result.error(ResultEnum.ERROR.getCode(),msg,
                    new ErrorInfo(OffsetDateTime.now(),request.getRequestURI(),msg,e.getMessage()
                ));
    }



}
