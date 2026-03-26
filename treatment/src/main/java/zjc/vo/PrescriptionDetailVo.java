package zjc.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PrescriptionDetailVo {
    private String prescriptionNo;
    private String consultationNo;
    private String petName;
    private String doctorName;
    private String diagnosis;
    private String usageAdvice;
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime issueTime;
    private List<PrescriptionItemVo> items;

    @Data
    public static class PrescriptionItemVo {
        private String medicineName;
        private String specification;
        private String dosage;
        private Integer quantity;
        private String unit;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
    }
}
