package zjc.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ConsultationListVo {
    private String consultationNo;
    private String petName;
    private String doctorName;
    private LocalDateTime visitDate;
    private String status;
    private String diagnosisResult;
    private Boolean hasPrescription;
    private Boolean hasTestSheet;
}
