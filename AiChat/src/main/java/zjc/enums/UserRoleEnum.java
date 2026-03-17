package zjc.enums;

import lombok.Getter;

/*
用户角色枚举
 */
@Getter
public enum UserRoleEnum {

    // 医生角色
    DOCTOR("DOCTOR", "医生", "专业兽医助手"),

    // 宠物主人角色
    OWNER("OWNER", "宠物主人", "宠物护理顾问");

    // 角色编码
    private final String code;

    // 角色描述
    private final String desc;

    // 角色身份
    private final String identity;

    UserRoleEnum(String code, String desc, String identity) {
        this.code = code;
        this.desc = desc;
        this.identity = identity;
    }

    // 根据编码获取角色
    public static UserRoleEnum fromCode(String code) {
        for (UserRoleEnum role : values()) {
            if (role.getCode().equals(code)) {
                return role;
            }
        }
        return null;
    }
}
