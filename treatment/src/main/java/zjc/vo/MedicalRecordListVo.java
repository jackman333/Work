package zjc.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 病例档案列表VO
 */
@Data
public class MedicalRecordListVo {
    private Long id;
    private String petName;
    private String doctorName;
    private LocalDateTime visitDate;
    private String chiefComplaint;
    private String diagnosis;
    private String treatmentPlan;
    private String prognosis;
    private Integer isContagious;
    private LocalDateTime createTime;
}
