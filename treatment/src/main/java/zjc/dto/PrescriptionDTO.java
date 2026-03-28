package zjc.dto;

import jakarta.validation.Valid;
import lombok.Data;

import java.util.List;

@Data
public class PrescriptionDTO {
    /**
     * 就诊单号
     */
    private String consultationNo;
    /**
     * 诊断结果
     */
    private String diagnosis;
    /**
    * 用药建议
    */
    private String usageAdvice;
    /**
     * 处方项
     */
    @Valid
    private List<PrescriptionItemDTO> items;
    @Data
    public static class PrescriptionItemDTO {
        /*
        药品
         */
        private Long medicineId;

        private String dosage;

        private Integer quantity;

        private String unit;
    }
}
