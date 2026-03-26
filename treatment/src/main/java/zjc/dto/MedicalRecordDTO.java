package zjc.dto;

import lombok.Data;

import java.time.LocalDateTime;
/*
电子病历建档DTO
 */
@Data
public class MedicalRecordDTO {
    private String consultationNo;
    private String presentIllnessHistory;
    private String pastHistory;
    private String examinationFindings;
    private String diagnosis;
    private String treatmentPlan;
    private String prognosis;
    private Integer isContagious;
}
