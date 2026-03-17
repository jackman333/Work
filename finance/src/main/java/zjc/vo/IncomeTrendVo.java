package zjc.vo;

import lombok.Data;

import java.math.BigDecimal;
/*
收益趋势
 */
@Data
public class IncomeTrendVo {
    private String date;
    private BigDecimal income;
    private Integer orderCount;
}
