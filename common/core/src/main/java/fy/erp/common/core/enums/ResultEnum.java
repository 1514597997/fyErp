package fy.erp.common.core.enums;


import lombok.Getter;
import lombok.ToString;

/**
 * I18N 统一结果码
 */
@Getter
@ToString
public enum ResultEnum  {


    SUCCESS(200, "core.result.success"),
    BAD_REQUEST(400, "core.result.bad_request"),

    UNAUTHORIZED(401, "core.result.unauthorized"),
    FORBIDDEN(403, "core.result.forbidden"),
    NOT_FOUND(404, "core.result.not_found"),
    METHOD_NOT_ALLOWED(405, "core.result.method_not_allowed"),
    ERROR(500, "core.result.error"),
    ERROR_SERVICE(500, "core.result.error_service");

    private final int code;
    private final String message;

    ResultEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }


}
