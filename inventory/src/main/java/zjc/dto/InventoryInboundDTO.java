package zjc.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
/*
入库参数
 */
@Data
public class InventoryInboundDTO {
    private Long medicineId;
    private Long supplierId;
    private Integer quantity;
    private LocalDate productionDate;
    private LocalDate expiryDate;
    private BigDecimal purchasePrice;
    private String warehouseLocation;
    private Long relatedId;
    private String relatedType;
    private String remark;
}
