package zjc.enums;

import lombok.Getter;

@Getter
public enum ResultCodeEnum {
    // 成功
    SUCCESS(200, "操作成功"),
    // 通用失败
    FAIL(500, "操作失败"),
    // 客户端错误
    PARAM_ERROR(400, "参数无效"),
    UNAUTHORIZED(401, "未登录或token过期"),
    FORBIDDEN(403, "无权限访问"),

    // 认证错误
    USERNAME_PASSWORD_ERROR(450,"用户名或密码不能为空"),
    USERNAME_EXIST(450,"用户名已存在"),



    // 业务自定义错误
    USER_NOT_EXIST(600, "用户不存在"),
    PASSWORD_ERROR(601, "密码错误"),
    ROLE_NOT_EXIST(602, "角色不存在");

    private final Integer code; // 状态码
    private final String msg;   // 提示信息

    ResultCodeEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
