package zjc.service;

import zjc.vo.IncomeCompositionVo;
import zjc.vo.IncomeOverviewVo;
import zjc.vo.IncomeTrendVo;
import zjc.vo.PaymentMethodVo;

import java.time.LocalDate;
import java.util.List;

public interface IncomeStatsService {

    IncomeOverviewVo getOverview();

    List<IncomeTrendVo> getTrend(LocalDate startDate, LocalDate endDate);

    List<IncomeCompositionVo> getComposition();

    List<PaymentMethodVo> getPaymentMethodStats();
}
