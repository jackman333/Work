package zjc.enums;

import lombok.Getter;

/*
消息角色枚举
 */
@Getter
public enum MessageRoleEnum {

    //系统消息
    SYSTEM("system", "系统提示"),

    //用户消息
    USER("user", "用户"),

    //模型回复消息
    ASSISTANT("assistant", "助手");

    //角色编码
    private final String code;

    //角色描述
    private final String desc;

    MessageRoleEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
