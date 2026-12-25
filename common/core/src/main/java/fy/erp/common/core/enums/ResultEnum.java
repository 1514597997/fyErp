package fy.erp.common.core.enums;


import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public enum ResultEnum  {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),

    UNAUTHORIZED(401, "未授权/未登录"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "未找到资源"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),
    ERROR(500, "服务器错误"),
    ERROR_SERVICE(500, "业务异常");

    private final int code;
    private final String message;

    ResultEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }


}
