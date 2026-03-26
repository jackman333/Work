package zjc.dto;

import jakarta.validation.Valid;
import lombok.Data;

import java.util.List;

@Data
public class PrescriptionDTO {

    private String consultationNo;

    private String diagnosis;

    private String usageAdvice;

    @Valid
    private List<PrescriptionItemDTO> items;

    @Data
    public static class PrescriptionItemDTO {

        private Long medicineId;

        private String dosage;

        private Integer quantity;

        private String unit;
    }
}
