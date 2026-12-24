package fy.erp.common.core.exception;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

import java.time.OffsetDateTime;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ErrorInfo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 异常状态码
     */
    private Integer status;

    /**
     * 异常时间
     */
    private OffsetDateTime timestamp;

    /**
     * 异常信息
     */
    private String message;

    /**
     * 异常路径
     */
    private String path;

    /**
     * 错误类型
     */
    private String error;
}
