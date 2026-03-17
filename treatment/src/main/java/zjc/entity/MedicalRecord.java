package zjc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 电子病历表
 * @TableName medical_record
 */
@TableName(value ="medical_record")
@Data
public class MedicalRecord {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 就诊ID（一对一）
     */
    private Long consultationId;

    /**
     * 宠物ID
     */
    private Long petId;

    /**
     * 主治医生ID
     */
    private Long doctorId;

    /**
     * 主诉
     */
    private String chiefComplaint;

    /**
     * 现病史
     */
    private String presentIllnessHistory;

    /**
     * 既往史
     */
    private String pastHistory;

    /**
     * 体格检查
     */
    private String examinationFindings;

    /**
     * 诊断结论（支持多诊断，JSON）
     */
    private String diagnosis;

    /**
     * 治疗方案
     */
    private String treatmentPlan;

    /**
     * 预后评估
     */
    private String prognosis;

    /**
     * 是否传染病：0-否 1-是
     */
    private Integer isContagious;

    /**
     * 
     */
    private LocalDateTime createTime;

    /**
     * 
     */
    private LocalDateTime updateTime;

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
        MedicalRecord other = (MedicalRecord) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getConsultationId() == null ? other.getConsultationId() == null : this.getConsultationId().equals(other.getConsultationId()))
            && (this.getPetId() == null ? other.getPetId() == null : this.getPetId().equals(other.getPetId()))
            && (this.getDoctorId() == null ? other.getDoctorId() == null : this.getDoctorId().equals(other.getDoctorId()))
            && (this.getChiefComplaint() == null ? other.getChiefComplaint() == null : this.getChiefComplaint().equals(other.getChiefComplaint()))
            && (this.getPresentIllnessHistory() == null ? other.getPresentIllnessHistory() == null : this.getPresentIllnessHistory().equals(other.getPresentIllnessHistory()))
            && (this.getPastHistory() == null ? other.getPastHistory() == null : this.getPastHistory().equals(other.getPastHistory()))
            && (this.getExaminationFindings() == null ? other.getExaminationFindings() == null : this.getExaminationFindings().equals(other.getExaminationFindings()))
            && (this.getDiagnosis() == null ? other.getDiagnosis() == null : this.getDiagnosis().equals(other.getDiagnosis()))
            && (this.getTreatmentPlan() == null ? other.getTreatmentPlan() == null : this.getTreatmentPlan().equals(other.getTreatmentPlan()))
            && (this.getPrognosis() == null ? other.getPrognosis() == null : this.getPrognosis().equals(other.getPrognosis()))
            && (this.getIsContagious() == null ? other.getIsContagious() == null : this.getIsContagious().equals(other.getIsContagious()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
            && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getConsultationId() == null) ? 0 : getConsultationId().hashCode());
        result = prime * result + ((getPetId() == null) ? 0 : getPetId().hashCode());
        result = prime * result + ((getDoctorId() == null) ? 0 : getDoctorId().hashCode());
        result = prime * result + ((getChiefComplaint() == null) ? 0 : getChiefComplaint().hashCode());
        result = prime * result + ((getPresentIllnessHistory() == null) ? 0 : getPresentIllnessHistory().hashCode());
        result = prime * result + ((getPastHistory() == null) ? 0 : getPastHistory().hashCode());
        result = prime * result + ((getExaminationFindings() == null) ? 0 : getExaminationFindings().hashCode());
        result = prime * result + ((getDiagnosis() == null) ? 0 : getDiagnosis().hashCode());
        result = prime * result + ((getTreatmentPlan() == null) ? 0 : getTreatmentPlan().hashCode());
        result = prime * result + ((getPrognosis() == null) ? 0 : getPrognosis().hashCode());
        result = prime * result + ((getIsContagious() == null) ? 0 : getIsContagious().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", consultationId=").append(consultationId);
        sb.append(", petId=").append(petId);
        sb.append(", doctorId=").append(doctorId);
        sb.append(", chiefComplaint=").append(chiefComplaint);
        sb.append(", presentIllnessHistory=").append(presentIllnessHistory);
        sb.append(", pastHistory=").append(pastHistory);
        sb.append(", examinationFindings=").append(examinationFindings);
        sb.append(", diagnosis=").append(diagnosis);
        sb.append(", treatmentPlan=").append(treatmentPlan);
        sb.append(", prognosis=").append(prognosis);
        sb.append(", isContagious=").append(isContagious);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append("]");
        return sb.toString();
    }
}