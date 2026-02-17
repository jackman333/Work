package zjc.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PriceItemOptionVo {
    private String itemCode;
    private String itemName;
    private BigDecimal price;
}
