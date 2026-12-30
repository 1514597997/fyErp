package fy.erp.common.web.exception;


import fy.erp.common.core.enums.ResultEnum;
import fy.erp.common.core.exception.BaseException;
import fy.erp.common.core.exception.ErrorInfo;
import fy.erp.common.core.utils.MessageUtils;
import fy.erp.common.core.utils.OffsetDateTimeUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageUtils messageUtils;


    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ErrorInfo> handleBaseException(BaseException baseException, HttpServletRequest request) {
        String msg=messageUtils.getMessage(ResultEnum.ERROR.getMessage());
        log.error(messageUtils.getMessage("web.GlobalExceptionHandler.BaseException",request.getRequestURI(),msg,baseException.getMessage()),baseException);
        //TODO业务异常处理执行回滚sql
        if(baseException.isRollback()){
            //执行回滚sql
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorInfo(OffsetDateTimeUtil.getNow(),msg,request.getRequestURI(),baseException.getMessage()));
    }


    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorInfo> handleUnknownException(Exception e, HttpServletRequest request) {
        String msg=messageUtils.getMessage(ResultEnum.ERROR.getMessage());
        log.error(messageUtils.getMessage("web.GlobalExceptionHandler.handleUnknownException",request.getRequestURI(),msg,e.getMessage()),e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorInfo(OffsetDateTimeUtil.getNow(),msg,request.getRequestURI(),e.getMessage()));
    }



}
