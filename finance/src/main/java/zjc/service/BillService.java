package zjc.service;

import zjc.Vo.PageResult;
import zjc.result.Result;
import zjc.vo.BillDetailVo;
import zjc.dto.SettleBillDto;

public interface BillService {
    Result<String> createBillFromPrescription(Long prescriptionId);
    Result<Void> settleBill(SettleBillDto dto);
    Result<BillDetailVo> getBillDetail(Long billId);

    PageResult getTodayWaitBill();
}
