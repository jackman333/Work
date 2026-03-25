package zjc.Dto;

import lombok.Data;

@Data
public class UserAddDTO {
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String email;
    private String avatar;
    private Long deptId;
    private String title;
    private String roleType;
}
