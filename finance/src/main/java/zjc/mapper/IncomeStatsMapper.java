package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import zjc.vo.IncomeCompositionVo;
import zjc.vo.IncomeOverviewVo;
import zjc.vo.IncomeTrendVo;
import zjc.vo.PaymentMethodVo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface IncomeStatsMapper{

    BigDecimal selectTodayIncome();

    BigDecimal selectMonthIncome();

    BigDecimal selectTotalIncome();

    BigDecimal selectPendingAmount();

    Integer selectTodayOrderCount();

    Integer selectMonthOrderCount();

    List<IncomeTrendVo> selectIncomeTrend(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    List<IncomeCompositionVo> selectIncomeComposition();

    List<PaymentMethodVo> selectPaymentMethodStats();
}
