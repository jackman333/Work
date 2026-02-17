package zjc.dto;

import jakarta.validation.Valid;
import lombok.Data;

import java.util.List;

/**
 * 开具处方DTO
 */
@Data
public class PrescriptionDTO {

    /** 就诊ID */
    private Long consultationId;

    /** 宠物ID */
    private Long petId;

    /** 开方医生ID */
    private Long doctorId;

    /** 临床诊断 */
    private String diagnosis;

    /** 用药嘱托 */
    private String usageAdvice;

    /** 处方明细列表 */
    @Valid
    private List<PrescriptionItemDTO> items;

    /**
     * 处方明细DTO
     */
    @Data
    public static class PrescriptionItemDTO {

        /** 药品ID */
        private Long medicineId;

        /** 用法用量 */
        private String dosage;

        /** 数量 */
        private Integer quantity;

        /** 单位 */
        private String unit;
    }
}
