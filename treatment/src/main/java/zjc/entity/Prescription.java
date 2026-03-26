package zjc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 处方主表
 * @TableName prescription
 */
@TableName(value ="prescription")
@Data
public class Prescription {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 处方单号
     */
    private String prescriptionNo;

    /**
     * 就诊ID
     */
    private Long consultationId;

    /**
     * 
     */
    private Long petId;

    /**
     * 开方医生ID
     */
    private Long doctorId;

    /**
     * 临床诊断（冗余存储，方便查询）
     */
    private String diagnosis;

    /**
     * 处方总金额
     */
    private BigDecimal totalAmount;

    /**
     * 状态
     */
    private String status;

    /**
     * 用药嘱托
     */
    private String usageAdvice;

    /**
     * 开具时间
     */
    private LocalDateTime issueTime;

    /**
     * 
     */
    private LocalDateTime createTime;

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
        Prescription other = (Prescription) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getPrescriptionNo() == null ? other.getPrescriptionNo() == null : this.getPrescriptionNo().equals(other.getPrescriptionNo()))
            && (this.getConsultationId() == null ? other.getConsultationId() == null : this.getConsultationId().equals(other.getConsultationId()))
            && (this.getPetId() == null ? other.getPetId() == null : this.getPetId().equals(other.getPetId()))
            && (this.getDoctorId() == null ? other.getDoctorId() == null : this.getDoctorId().equals(other.getDoctorId()))
            && (this.getDiagnosis() == null ? other.getDiagnosis() == null : this.getDiagnosis().equals(other.getDiagnosis()))
            && (this.getTotalAmount() == null ? other.getTotalAmount() == null : this.getTotalAmount().equals(other.getTotalAmount()))
            && (this.getStatus() == null ? other.getStatus() == null : this.getStatus().equals(other.getStatus()))
            && (this.getUsageAdvice() == null ? other.getUsageAdvice() == null : this.getUsageAdvice().equals(other.getUsageAdvice()))
            && (this.getIssueTime() == null ? other.getIssueTime() == null : this.getIssueTime().equals(other.getIssueTime()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getPrescriptionNo() == null) ? 0 : getPrescriptionNo().hashCode());
        result = prime * result + ((getConsultationId() == null) ? 0 : getConsultationId().hashCode());
        result = prime * result + ((getPetId() == null) ? 0 : getPetId().hashCode());
        result = prime * result + ((getDoctorId() == null) ? 0 : getDoctorId().hashCode());
        result = prime * result + ((getDiagnosis() == null) ? 0 : getDiagnosis().hashCode());
        result = prime * result + ((getTotalAmount() == null) ? 0 : getTotalAmount().hashCode());
        result = prime * result + ((getStatus() == null) ? 0 : getStatus().hashCode());
        result = prime * result + ((getUsageAdvice() == null) ? 0 : getUsageAdvice().hashCode());
        result = prime * result + ((getIssueTime() == null) ? 0 : getIssueTime().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", prescriptionNo=").append(prescriptionNo);
        sb.append(", consultationId=").append(consultationId);
        sb.append(", petId=").append(petId);
        sb.append(", doctorId=").append(doctorId);
        sb.append(", diagnosis=").append(diagnosis);
        sb.append(", totalAmount=").append(totalAmount);
        sb.append(", status=").append(status);
        sb.append(", usageAdvice=").append(usageAdvice);
        sb.append(", issueTime=").append(issueTime);
        sb.append(", createTime=").append(createTime);
        sb.append("]");
        return sb.toString();
    }
}