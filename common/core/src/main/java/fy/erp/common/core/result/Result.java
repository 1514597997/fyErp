package fy.erp.common.core.result;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import fy.erp.common.core.enums.ResultEnum;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Result<T extends Serializable> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private int code;
    private String message;
    private T data;
    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T extends Serializable> Result<T> success(T data) {
        return new Result<>(ResultEnum.SUCCESS.getCode(), ResultEnum.SUCCESS.getMessage(), data);
    }

    public static <T extends Serializable> Result<T>  error( String message) {
        return new Result<>(ResultEnum.ERROR.getCode(), message, null);
    }


    public static <T extends Serializable> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }

    public static <T extends Serializable> Result<T> error(int code, String message, T data) {
        return new Result<>(code, message, data);
    }
}
