package zjc.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 库存扣减结果DTO
 */
@Data
@Builder
public class InventoryDeductDTO {

    /** 库存批次ID */
    private Long inventoryId;

    /** 批次号 */
    private String batchNo;

    /** 扣减数量 */
    private Integer deductQuantity;

    /** 单价 */
    private BigDecimal unitPrice;

    /** 小计金额 */
    private BigDecimal totalPrice;

    /** 扣减前库存 */
    private Integer beforeStock;

    /** 扣减后库存 */
    private Integer afterStock;
}
