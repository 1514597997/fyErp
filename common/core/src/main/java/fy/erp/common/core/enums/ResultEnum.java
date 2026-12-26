package fy.erp.common.core.enums;


import lombok.Getter;
import lombok.ToString;

/**
 * I18N 统一结果码
 */
@Getter
@ToString
public enum ResultEnum  {


    SUCCESS(200, "result.success"),
    BAD_REQUEST(400, "result.bad_request"),

    UNAUTHORIZED(401, "result.unauthorized"),
    FORBIDDEN(403, "result.forbidden"),
    NOT_FOUND(404, "result.not_found"),
    METHOD_NOT_ALLOWED(405, "result.method_not_allowed"),
    ERROR(500, "result.error"),
    ERROR_SERVICE(500, "result.error_service");

    private final int code;
    private final String message;

    ResultEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }


}
