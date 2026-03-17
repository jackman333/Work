package zjc.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
/*
预警列表VO
 */
@Data
public class InventoryAlertVo {

    private Long id;

    private Long medicineId;

    private String medicineName;

    private String alertType;

    private String alertTypeDesc;

    private Integer currentQuantity;

    private Integer thresholdValue;

    private String batchNo;

    private LocalDate expiryDate;

    private String status;

    private String statusDesc;

    private String handleRemark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
