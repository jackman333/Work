package zjc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 就诊记录表
 * @TableName consultation
 */
@TableName(value ="consultation")
@Data
public class Consultation {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 就诊单号
     */
    private String consultationNo;

    /**
     * 关联预约ID（现场挂号可为空）
     */
    private Long appointmentId;

    /**
     * 宠物ID
     */
    private Long petId;

    /**
     * 主人ID
     */
    private Long ownerId;

    /**
     * 接诊医生ID
     */
    private Long doctorId;

    /**
     * 协助护士ID
     */
    private Long nurseId;

    /**
     * 就诊日期
     */
    private LocalDate visitDate;

    /**
     * 就诊状态
     */
    private Object status;

    /**
     * 当日体重(kg)
     */
    private BigDecimal weight;

    /**
     * 体温(℃)
     */
    private BigDecimal temperature;

    /**
     * 心率(次/分)
     */
    private Integer heartRate;

    /**
     * 主诉/症状描述
     */
    private String symptomDesc;

    /**
     * 初步诊断
     */
    private String diagnosisResult;

    /**
     * 治疗建议
     */
    private String treatmentAdvice;

    /**
     * 是否急诊：0-否 1-是
     */
    private Integer isEmergency;

    /**
     * 
     */
    private LocalDateTime createTime;

    /**
     * 就诊结束时间
     */
    private LocalDateTime endTime;

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        Consultation other = (Consultation) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getConsultationNo() == null ? other.getConsultationNo() == null : this.getConsultationNo().equals(other.getConsultationNo()))
            && (this.getAppointmentId() == null ? other.getAppointmentId() == null : this.getAppointmentId().equals(other.getAppointmentId()))
            && (this.getPetId() == null ? other.getPetId() == null : this.getPetId().equals(other.getPetId()))
            && (this.getOwnerId() == null ? other.getOwnerId() == null : this.getOwnerId().equals(other.getOwnerId()))
            && (this.getDoctorId() == null ? other.getDoctorId() == null : this.getDoctorId().equals(other.getDoctorId()))
            && (this.getNurseId() == null ? other.getNurseId() == null : this.getNurseId().equals(other.getNurseId()))
            && (this.getVisitDate() == null ? other.getVisitDate() == null : this.getVisitDate().equals(other.getVisitDate()))
            && (this.getStatus() == null ? other.getStatus() == null : this.getStatus().equals(other.getStatus()))
            && (this.getWeight() == null ? other.getWeight() == null : this.getWeight().equals(other.getWeight()))
            && (this.getTemperature() == null ? other.getTemperature() == null : this.getTemperature().equals(other.getTemperature()))
            && (this.getHeartRate() == null ? other.getHeartRate() == null : this.getHeartRate().equals(other.getHeartRate()))
            && (this.getSymptomDesc() == null ? other.getSymptomDesc() == null : this.getSymptomDesc().equals(other.getSymptomDesc()))
            && (this.getDiagnosisResult() == null ? other.getDiagnosisResult() == null : this.getDiagnosisResult().equals(other.getDiagnosisResult()))
            && (this.getTreatmentAdvice() == null ? other.getTreatmentAdvice() == null : this.getTreatmentAdvice().equals(other.getTreatmentAdvice()))
            && (this.getIsEmergency() == null ? other.getIsEmergency() == null : this.getIsEmergency().equals(other.getIsEmergency()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
            && (this.getEndTime() == null ? other.getEndTime() == null : this.getEndTime().equals(other.getEndTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getConsultationNo() == null) ? 0 : getConsultationNo().hashCode());
        result = prime * result + ((getAppointmentId() == null) ? 0 : getAppointmentId().hashCode());
        result = prime * result + ((getPetId() == null) ? 0 : getPetId().hashCode());
        result = prime * result + ((getOwnerId() == null) ? 0 : getOwnerId().hashCode());
        result = prime * result + ((getDoctorId() == null) ? 0 : getDoctorId().hashCode());
        result = prime * result + ((getNurseId() == null) ? 0 : getNurseId().hashCode());
        result = prime * result + ((getVisitDate() == null) ? 0 : getVisitDate().hashCode());
        result = prime * result + ((getStatus() == null) ? 0 : getStatus().hashCode());
        result = prime * result + ((getWeight() == null) ? 0 : getWeight().hashCode());
        result = prime * result + ((getTemperature() == null) ? 0 : getTemperature().hashCode());
        result = prime * result + ((getHeartRate() == null) ? 0 : getHeartRate().hashCode());
        result = prime * result + ((getSymptomDesc() == null) ? 0 : getSymptomDesc().hashCode());
        result = prime * result + ((getDiagnosisResult() == null) ? 0 : getDiagnosisResult().hashCode());
        result = prime * result + ((getTreatmentAdvice() == null) ? 0 : getTreatmentAdvice().hashCode());
        result = prime * result + ((getIsEmergency() == null) ? 0 : getIsEmergency().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getEndTime() == null) ? 0 : getEndTime().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", consultationNo=").append(consultationNo);
        sb.append(", appointmentId=").append(appointmentId);
        sb.append(", petId=").append(petId);
        sb.append(", ownerId=").append(ownerId);
        sb.append(", doctorId=").append(doctorId);
        sb.append(", nurseId=").append(nurseId);
        sb.append(", visitDate=").append(visitDate);
        sb.append(", status=").append(status);
        sb.append(", weight=").append(weight);
        sb.append(", temperature=").append(temperature);
        sb.append(", heartRate=").append(heartRate);
        sb.append(", symptomDesc=").append(symptomDesc);
        sb.append(", diagnosisResult=").append(diagnosisResult);
        sb.append(", treatmentAdvice=").append(treatmentAdvice);
        sb.append(", isEmergency=").append(isEmergency);
        sb.append(", createTime=").append(createTime);
        sb.append(", endTime=").append(endTime);
        sb.append("]");
        return sb.toString();
    }
}