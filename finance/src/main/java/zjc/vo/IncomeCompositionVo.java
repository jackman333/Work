package zjc.vo;

import lombok.Data;

import java.math.BigDecimal;
/*
收支组成
 */
@Data
public class IncomeCompositionVo {
    private String itemType;
    private String typeName;
    private BigDecimal amount;
    private BigDecimal percentage;
}
