package zjc.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
/*
收益概览
 */
@Data
public class IncomeOverviewVo {
    private BigDecimal todayIncome;
    private BigDecimal monthIncome;
    private BigDecimal totalIncome;
    private BigDecimal pendingAmount;
    private Integer todayOrderCount;
    private Integer monthOrderCount;
}
