package zjc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import zjc.Vo.PageResult;
import zjc.annotation.Log;
import zjc.dto.SettleBillDto;
import zjc.result.Result;
import zjc.service.BillService;
import zjc.service.IncomeStatsService;
import zjc.vo.BillDetailVo;
import zjc.vo.IncomeCompositionVo;
import zjc.vo.IncomeOverviewVo;
import zjc.vo.IncomeTrendVo;
import zjc.vo.PaymentMethodVo;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/finance")
public class FinanceController {
    @Autowired
    private BillService billService;
    @Autowired
    private IncomeStatsService incomeStatsService;
    /**
     * 创建账单
     */
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @PostMapping("/bill/from-prescription/{consultationNo}")
    public Result<String> create(@PathVariable("consultationNo") String consultationNo) {
        return billService.createBillFromPrescription(consultationNo);
    }
    /**
     * 结算账单
     */
    @Log(operation = "结算账单")
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @PostMapping("/bill/settle")
    public Result<Void> settle(@RequestBody SettleBillDto dto) {
        return billService.settleBill(dto);
    }
    /**
     * 获取账单详情
     */
    @PreAuthorize("hasAnyRole('ROLE_NURSE','ROLE_OWNER')")
    @GetMapping("/bill/{billNo}")
    public Result<BillDetailVo> detail(@PathVariable("billNo") String billNo) {
        return billService.getBillDetail(billNo);
    }
    /**
     * 根据petConsultationNo获取账单详情
     */
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @GetMapping("/bill/consultation/{consultationNo}")
    public Result<BillDetailVo> getByConsultationNo(@PathVariable("consultationNo") String consultationNo) {
        return billService.getBillByConsultationNo(consultationNo);
    }
    /**
     * 获取收入统计数据
     */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/stats/overview")
    public Result<IncomeOverviewVo> overview() {
        return Result.success(incomeStatsService.getOverview());
    }
    /*
    获取收入趋势
     */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/stats/trend")
    public Result<List<IncomeTrendVo>> trend(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(incomeStatsService.getTrend(startDate, endDate));
    }
    /*
    获取收入组成
     */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/stats/composition")
    public Result<List<IncomeCompositionVo>> composition() {
        return Result.success(incomeStatsService.getComposition());
    }
    /*
    获取收入支付方式统计
     */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/stats/payment-method")
    public Result<List<PaymentMethodVo>> paymentMethod() {
        return Result.success(incomeStatsService.getPaymentMethodStats());
    }
    /**
     * 护士查询当日待处理账单
     */
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @GetMapping("nurse/get/todaywait")
    public Result getTodayWait() {
        PageResult pageResult = billService.getTodayWaitBill();
        return Result.success(pageResult);
    }
}
