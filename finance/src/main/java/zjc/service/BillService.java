package zjc.service;

import zjc.Vo.PageResult;
import zjc.result.Result;
import zjc.vo.BillDetailVo;
import zjc.dto.SettleBillDto;

public interface BillService {
    Result<String> createBillFromPrescription(String consultationNo);
    Result<Void> settleBill(SettleBillDto dto);
    Result<BillDetailVo> getBillDetail(String billNo);
    Result<BillDetailVo> getBillByConsultationNo(String consultationNo);

    PageResult getTodayWaitBill();
}
