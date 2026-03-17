package zjc.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import zjc.mapper.IncomeStatsMapper;
import zjc.service.CacheService;
import zjc.service.IncomeStatsService;
import zjc.vo.IncomeCompositionVo;
import zjc.vo.IncomeOverviewVo;
import zjc.vo.IncomeTrendVo;
import zjc.vo.PaymentMethodVo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
/*
描述：收入统计服务实现类
 */
@Service
public class IncomeStatsServiceImpl implements IncomeStatsService {

    @Autowired
    private IncomeStatsMapper incomeStatsMapper;

    @Autowired
    private CacheService cacheService;
    //缓存前缀
    private static final String CACHE_PREFIX = "stats:";
    //缓存有效期
//    private static final Duration CACHE_TTL = Duration.ofMinutes(10);
    private static final Duration CACHE_TTL = Duration.ofMinutes(5);
    /*
    获取收入概览
     */
    @Override
    public IncomeOverviewVo getOverview() {
        return cacheService.getOrLoad(
                CACHE_PREFIX + "overview",
                IncomeOverviewVo.class,
                ()->this.loadOverviewFromDb(), //从数据库加载数据
                CACHE_TTL
        );
    }
    //从数据库加载数据
    private IncomeOverviewVo loadOverviewFromDb() {
        IncomeOverviewVo vo = new IncomeOverviewVo();
        vo.setTodayIncome(incomeStatsMapper.selectTodayIncome());
        vo.setMonthIncome(incomeStatsMapper.selectMonthIncome());
        vo.setTotalIncome(incomeStatsMapper.selectTotalIncome());
        vo.setPendingAmount(incomeStatsMapper.selectPendingAmount());
        vo.setTodayOrderCount(incomeStatsMapper.selectTodayOrderCount());
        vo.setMonthOrderCount(incomeStatsMapper.selectMonthOrderCount());
        return vo;
    }
    /*
    获取收入趋势
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<IncomeTrendVo> getTrend(LocalDate startDate, LocalDate endDate) {
        String cacheKey = CACHE_PREFIX + "trend:" + startDate + ":" + endDate;

        List<IncomeTrendVo> cached = cacheService.get(cacheKey, List.class);
        if (cached != null) {
            return cached;
        }
        List<IncomeTrendVo> result = incomeStatsMapper.selectIncomeTrend(startDate, endDate);

        if (result != null && !result.isEmpty()) {
            cacheService.set(cacheKey, result, CACHE_TTL);
        }
        return result;
    }
    /*
    获取收入组成
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<IncomeCompositionVo> getComposition() {
        return cacheService.getOrLoad(
                CACHE_PREFIX + "composition",
                List.class,
                ()->this.loadCompositionFromDb(),
                CACHE_TTL
        );
    }
    //从数据库加载数据
    private List<IncomeCompositionVo> loadCompositionFromDb() {
        List<IncomeCompositionVo> list = incomeStatsMapper.selectIncomeComposition();
        //获取总收入
        BigDecimal total = list.stream()
                .map(IncomeCompositionVo::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        for (IncomeCompositionVo vo : list) {
            //确保百分比不为负数
            if (total.compareTo(BigDecimal.ZERO) > 0) {
                //计算百分比
                BigDecimal percentage = vo.getAmount()
                        .multiply(new BigDecimal("100"))
                        .divide(total, 2, RoundingMode.HALF_UP);
                vo.setPercentage(percentage);
            } else {
                vo.setPercentage(BigDecimal.ZERO);
            }
        }
        return list;
    }/*
    获取支付方式统计
     */
    @Override
    @SuppressWarnings("unchecked")
    public List<PaymentMethodVo> getPaymentMethodStats() {
        return cacheService.getOrLoad(
                CACHE_PREFIX + "payment_method",
                List.class,
                ()->this.loadPaymentMethodFromDb(),
                CACHE_TTL
        );
    }
    //从数据库加载数据
    private List<PaymentMethodVo> loadPaymentMethodFromDb() {
        List<PaymentMethodVo> list = incomeStatsMapper.selectPaymentMethodStats();

        BigDecimal total = list.stream()
                .map(PaymentMethodVo::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        for (PaymentMethodVo vo : list) {
            if (total.compareTo(BigDecimal.ZERO) > 0) {

                BigDecimal percentage = vo.getAmount()
                        .multiply(new BigDecimal("100"))
                        .divide(total, 2, RoundingMode.HALF_UP);
                vo.setPercentage(percentage);
            } else {
                vo.setPercentage(BigDecimal.ZERO);
            }
        }
        return list;
    }
    /*
    清空所有缓存
     */
    public void clearAllCache() {
        cacheService.deleteByPattern(CACHE_PREFIX + "*");
    }
}
