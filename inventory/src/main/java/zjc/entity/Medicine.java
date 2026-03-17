package zjc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 药品字典表
 * @TableName medicine
 */
@TableName(value ="medicine")
@Data
public class Medicine {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 药品编码
     */
    private String medicineCode;

    /**
     * 药品通用名
     */
    private String medicineName;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 规格（如：0.25g*24片）
     */
    private String specification;

    /**
     * 生产厂家
     */
    private String manufacturer;

    /**
     * 单位（盒、瓶、支）
     */
    private String unit;

    /**
     * 剂型（片剂、注射剂、粉剂）
     */
    private String dosageForm;

    /**
     * 用法用量说明
     */
    private String usageDosage;

    /**
     * 禁忌症
     */
    private String contraindication;

    /**
     * 储存条件
     */
    private String storageCondition;

    /**
     * 进价（成本）
     */
    private BigDecimal purchasePrice;

    /**
     * 售价
     */
    private BigDecimal salePrice;

    /**
     * 库存预警阈值
     */
    private Integer warningThreshold;

    /**
     * 状态
     */
    private Object status;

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
        Medicine other = (Medicine) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getMedicineCode() == null ? other.getMedicineCode() == null : this.getMedicineCode().equals(other.getMedicineCode()))
            && (this.getMedicineName() == null ? other.getMedicineName() == null : this.getMedicineName().equals(other.getMedicineName()))
            && (this.getCategoryId() == null ? other.getCategoryId() == null : this.getCategoryId().equals(other.getCategoryId()))
            && (this.getSpecification() == null ? other.getSpecification() == null : this.getSpecification().equals(other.getSpecification()))
            && (this.getManufacturer() == null ? other.getManufacturer() == null : this.getManufacturer().equals(other.getManufacturer()))
            && (this.getUnit() == null ? other.getUnit() == null : this.getUnit().equals(other.getUnit()))
            && (this.getDosageForm() == null ? other.getDosageForm() == null : this.getDosageForm().equals(other.getDosageForm()))
            && (this.getUsageDosage() == null ? other.getUsageDosage() == null : this.getUsageDosage().equals(other.getUsageDosage()))
            && (this.getContraindication() == null ? other.getContraindication() == null : this.getContraindication().equals(other.getContraindication()))
            && (this.getStorageCondition() == null ? other.getStorageCondition() == null : this.getStorageCondition().equals(other.getStorageCondition()))
            && (this.getPurchasePrice() == null ? other.getPurchasePrice() == null : this.getPurchasePrice().equals(other.getPurchasePrice()))
            && (this.getSalePrice() == null ? other.getSalePrice() == null : this.getSalePrice().equals(other.getSalePrice()))
            && (this.getWarningThreshold() == null ? other.getWarningThreshold() == null : this.getWarningThreshold().equals(other.getWarningThreshold()))
            && (this.getStatus() == null ? other.getStatus() == null : this.getStatus().equals(other.getStatus()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
            && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getMedicineCode() == null) ? 0 : getMedicineCode().hashCode());
        result = prime * result + ((getMedicineName() == null) ? 0 : getMedicineName().hashCode());
        result = prime * result + ((getCategoryId() == null) ? 0 : getCategoryId().hashCode());
        result = prime * result + ((getSpecification() == null) ? 0 : getSpecification().hashCode());
        result = prime * result + ((getManufacturer() == null) ? 0 : getManufacturer().hashCode());
        result = prime * result + ((getUnit() == null) ? 0 : getUnit().hashCode());
        result = prime * result + ((getDosageForm() == null) ? 0 : getDosageForm().hashCode());
        result = prime * result + ((getUsageDosage() == null) ? 0 : getUsageDosage().hashCode());
        result = prime * result + ((getContraindication() == null) ? 0 : getContraindication().hashCode());
        result = prime * result + ((getStorageCondition() == null) ? 0 : getStorageCondition().hashCode());
        result = prime * result + ((getPurchasePrice() == null) ? 0 : getPurchasePrice().hashCode());
        result = prime * result + ((getSalePrice() == null) ? 0 : getSalePrice().hashCode());
        result = prime * result + ((getWarningThreshold() == null) ? 0 : getWarningThreshold().hashCode());
        result = prime * result + ((getStatus() == null) ? 0 : getStatus().hashCode());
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
        sb.append(", medicineCode=").append(medicineCode);
        sb.append(", medicineName=").append(medicineName);
        sb.append(", categoryId=").append(categoryId);
        sb.append(", specification=").append(specification);
        sb.append(", manufacturer=").append(manufacturer);
        sb.append(", unit=").append(unit);
        sb.append(", dosageForm=").append(dosageForm);
        sb.append(", usageDosage=").append(usageDosage);
        sb.append(", contraindication=").append(contraindication);
        sb.append(", storageCondition=").append(storageCondition);
        sb.append(", purchasePrice=").append(purchasePrice);
        sb.append(", salePrice=").append(salePrice);
        sb.append(", warningThreshold=").append(warningThreshold);
        sb.append(", status=").append(status);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append("]");
        return sb.toString();
    }
}