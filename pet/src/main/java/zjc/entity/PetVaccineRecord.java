package zjc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 宠物疫苗记录表
 * @TableName pet_vaccine_record
 */
@TableName(value ="pet_vaccine_record")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PetVaccineRecord {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 宠物ID
     */
    private Long petId;

    /**
     * 疫苗名称（如：狂犬疫苗、妙三多）
     */
    private String vaccineName;

    /**
     * 疫苗批号
     */
    private String vaccineBatch;

    /**
     * 接种日期
     */
    private LocalDate vaccinateDate;

    /**
     * 下次接种日期（用于到期提醒）
     */
    private LocalDate nextDueDate;

    /**
     * 接种医生ID（sys_user.id）
     */
    private Long vaccinatedBy;

    /**
     * 接种医院（外院记录）
     */
    private String hospitalName;

    /**
     * 免疫证号
     */
    private String certificateNo;

    /**
     * 状态
     */
    private String status;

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
        PetVaccineRecord other = (PetVaccineRecord) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getPetId() == null ? other.getPetId() == null : this.getPetId().equals(other.getPetId()))
            && (this.getVaccineName() == null ? other.getVaccineName() == null : this.getVaccineName().equals(other.getVaccineName()))
            && (this.getVaccineBatch() == null ? other.getVaccineBatch() == null : this.getVaccineBatch().equals(other.getVaccineBatch()))
            && (this.getVaccinateDate() == null ? other.getVaccinateDate() == null : this.getVaccinateDate().equals(other.getVaccinateDate()))
            && (this.getNextDueDate() == null ? other.getNextDueDate() == null : this.getNextDueDate().equals(other.getNextDueDate()))
            && (this.getVaccinatedBy() == null ? other.getVaccinatedBy() == null : this.getVaccinatedBy().equals(other.getVaccinatedBy()))
            && (this.getHospitalName() == null ? other.getHospitalName() == null : this.getHospitalName().equals(other.getHospitalName()))
            && (this.getCertificateNo() == null ? other.getCertificateNo() == null : this.getCertificateNo().equals(other.getCertificateNo()))
            && (this.getStatus() == null ? other.getStatus() == null : this.getStatus().equals(other.getStatus()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getPetId() == null) ? 0 : getPetId().hashCode());
        result = prime * result + ((getVaccineName() == null) ? 0 : getVaccineName().hashCode());
        result = prime * result + ((getVaccineBatch() == null) ? 0 : getVaccineBatch().hashCode());
        result = prime * result + ((getVaccinateDate() == null) ? 0 : getVaccinateDate().hashCode());
        result = prime * result + ((getNextDueDate() == null) ? 0 : getNextDueDate().hashCode());
        result = prime * result + ((getVaccinatedBy() == null) ? 0 : getVaccinatedBy().hashCode());
        result = prime * result + ((getHospitalName() == null) ? 0 : getHospitalName().hashCode());
        result = prime * result + ((getCertificateNo() == null) ? 0 : getCertificateNo().hashCode());
        result = prime * result + ((getStatus() == null) ? 0 : getStatus().hashCode());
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
        sb.append(", petId=").append(petId);
        sb.append(", vaccineName=").append(vaccineName);
        sb.append(", vaccineBatch=").append(vaccineBatch);
        sb.append(", vaccinateDate=").append(vaccinateDate);
        sb.append(", nextDueDate=").append(nextDueDate);
        sb.append(", vaccinatedBy=").append(vaccinatedBy);
        sb.append(", hospitalName=").append(hospitalName);
        sb.append(", certificateNo=").append(certificateNo);
        sb.append(", status=").append(status);
        sb.append(", createTime=").append(createTime);
        sb.append("]");
        return sb.toString();
    }
}