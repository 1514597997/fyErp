package fy.erp.common.core.exception;

import lombok.Data;

import java.io.Serializable;

@Data
public class BaseException extends RuntimeException implements Serializable{

    private static final long serialVersionUID = 1L;

    private String code;
    private String message;
    public BaseException(String code, String message) {
        this.code = code;
        this.message = message;
    }

}
