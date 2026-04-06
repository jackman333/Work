package zjc.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 医生接诊单列表VO
 */
@Data
public class DoctorConsultationVo {
    private String consultationNo;      // 就诊号
    private String ownerName;           // 主人姓名
    private String petName;             // 宠物姓名
    private Integer petAge;             // 宠物年龄（岁）
    private String allergies;           // 过敏史
    private BigDecimal weight;          // 体重
    private BigDecimal temperature;     // 体温
    private Integer heartRate;          // 心率
}
