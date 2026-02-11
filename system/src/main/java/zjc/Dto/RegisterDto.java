package zjc.Dto;

import lombok.Data;

/*
注册接收参数VO
 */
@Data
public class RegisterDto {
    /**
     * 登录账号
     */
    private String username;

    /**
     * 加密密码
     */
    private String password;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 头像URL
     */
    private String avatar;
    /**
     * 角色类型
     */
    private Object roleType;
    /**
     * 科室ID（医生专用）
     */
    private Long deptId;

    /**
     * 职称（医生：主治医师/副主任医师等）
     */
    private String title;

    /**
     * 状态：0-禁用 1-启用
     */
    private Integer status;
    /**
     * 逻辑删除
     */
    private Integer deleted;
}
