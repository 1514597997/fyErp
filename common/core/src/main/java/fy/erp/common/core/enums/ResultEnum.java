package fy.erp.common.core.enums;

import lombok.Getter;

@Getter
public enum ResultEnum implements IResultCode{

    SUCCESS(200, "成功"),
    ERROR(500, "服务器错误"),
    UNAUTHORIZED(401, "未授权/未登录"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "未找到资源");

    private final int code;
    private final String message;

    ResultEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }

}
