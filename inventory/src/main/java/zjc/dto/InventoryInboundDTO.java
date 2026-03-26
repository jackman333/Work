package zjc.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class InventoryInboundDTO {
    private String medicineCode;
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
