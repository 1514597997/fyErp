package fy.erp.common.core.exception;




import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;

@Getter
public class BaseException extends RuntimeException implements Serializable{

    @Serial
    private static final long serialVersionUID = 1L;

    private final boolean rollback;

    public BaseException(String message, Throwable cause, boolean rollback) {
        super(message, cause);
        this.rollback = rollback;
    }

    public BaseException(String message, boolean rollback) {
        super(message);
        this.rollback = rollback;
    }




}
