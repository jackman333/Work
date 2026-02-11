package zjc.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class PetAddDTO {
    private Long ownerId;           // 主人ID
    @NotBlank(message = "宠物昵称不能为空")
    private String petName;         // 宠物昵称
    @NotBlank(message = "物种不能为空")
    private String species;         // 物种（DOG/CAT/RABBIT/BIRD/OTHER）
    private String breed;           // 品种
    private String gender;          // 性别（MALE/FEMALE）
    private LocalDate birthday;     // 出生日期
    private BigDecimal weight;      // 体重(kg)
    private String color;           // 毛色
    private String photoUrl;        // 照片URL
    private String allergies;       // 过敏史
    private String remark;          // 备注
}
