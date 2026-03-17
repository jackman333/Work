package zjc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
/*
库存预警
 */
@TableName("inventory_alert")
@Data
public class InventoryAlert {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long medicineId;

    private String medicineName;

    private String alertType;

    private Integer currentQuantity;

    private Integer thresholdValue;

    private String batchNo;

    private LocalDate expiryDate;

    private String status;

    private String handleRemark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
