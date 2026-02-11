package zjc.entity;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PetUpdateDTO {
    @NotNull(message = "宠物ID不能为空")
    private Long id;                // 宠物ID
    private Long ownerId;           // 主人ID
    private String petName;         // 宠物昵称
    private String species;         // 物种
    private String breed;           // 品种
    private String gender;          // 性别
    private LocalDate birthday;     // 出生日期
    private BigDecimal weight;      // 体重
    private String color;           // 毛色
    private String photoUrl;        // 照片URL
    private String status;          // 状态
    private String allergies;       // 过敏史
    private String remark;          // 备注
}
