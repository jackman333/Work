package zjc.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PetVO {
    private Long id;                // 宠物ID
    private Long ownerId;           // 主人ID
    private String petName;         // 宠物昵称
    private String species;         // 物种
    private String breed;           // 品种
    private String gender;          // 性别
    private LocalDate birthday;     // 出生日期
    private BigDecimal weight;      // 体重(kg)
    private String color;           // 毛色
    private String photoUrl;        // 照片URL
    private String status;          // 状态
    private String allergies;       // 过敏史
    private String remark;          // 备注
    private LocalDateTime createTime; // 创建时间
    private LocalDateTime updateTime; // 更新时间
}
