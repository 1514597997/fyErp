package fy.erp.common.core.exception;

import fy.erp.common.core.enums.ResultEnum;
import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;

@Getter
public class BaseException extends RuntimeException implements Serializable{

    @Serial
    private static final long serialVersionUID = 1L;

    private final int code;
    public BaseException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BaseException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public BaseException(String message) {
        super(message);
        this.code = ResultEnum.ERROR.getCode();
    }

}
