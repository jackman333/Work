package zjc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zjc.Vo.PageResult;
import zjc.dto.SettleBillDto;
import zjc.entity.*;
import zjc.enums.BillItemTypeEnum;
import zjc.mapper.*;
import zjc.result.Result;
import zjc.service.BillService;
import zjc.service.CacheService;
import zjc.utils.OrderNoGenerator;
import zjc.utils.SecurityContextUtil;
import zjc.vo.BillDetailVo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BillServiceImpl extends ServiceImpl<BillMapper, Bill> implements BillService {

    private final BillMapper billMapper;
    private final BillItemMapper billItemMapper;
    private final PrescriptionMapper prescriptionMapper;
    private final PrescriptionItemMapper prescriptionItemMapper;
    private final ConsultationMapper consultationMapper;
    private final InspectionTestSheetMapper inspectionTestSheetMapper;
    private final PetOwnerMapper petOwnerMapper;
    private final CacheService cacheService;
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> createBillFromPrescription(String consultationNo) {
        try {
            Consultation consultation = consultationMapper.selectByConsultationNo(consultationNo);
            if (consultation == null) {
                return Result.fail("就诊记录不存在: " + consultationNo);
            }

            Prescription prescription = prescriptionMapper.selectByConsultationId(consultation.getId());
            if (prescription == null) {
                return Result.fail("该就诊记录无处方");
            }

            List<PrescriptionItem> items = prescriptionItemMapper.selectList(
                    new QueryWrapper<PrescriptionItem>()
                            .eq("prescription_id", prescription.getId())
            );
            if (items == null || items.isEmpty()) {
                return Result.fail("处方明细为空");
            }
            //计算药品费用
            BigDecimal PrescriptionAmount = items.stream()
                    .map(PrescriptionItem::getTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            //计算检验费用
            BigDecimal CheckAmount =inspectionTestSheetMapper.selectbycid(consultation.getId());
            if (CheckAmount==null)
                CheckAmount=BigDecimal.ZERO;
            //预约费用（仅限有预约的就诊）
            BigDecimal AppointmentAmount = BigDecimal.ZERO;
            if (consultation.getAppointmentId() != null) {
                AppointmentAmount = new BigDecimal("50");
            }
            //医生诊疗费
            BigDecimal ConsultationAmount = new BigDecimal("100");
            //计算总金额
            BigDecimal totalAmount = PrescriptionAmount
                    .add(CheckAmount)
                    .add(AppointmentAmount)
                    .add(ConsultationAmount);

            String billNo= OrderNoGenerator.generate("B");

            Bill bill = new Bill();
            bill.setBillNo(billNo);
            bill.setConsultationId(consultation.getId());
            bill.setOwnerId(consultation.getOwnerId());
            bill.setPetId(consultation.getPetId());
            bill.setTotalAmount(totalAmount);
            String memberlevel=petOwnerMapper.selectById(consultation.getOwnerId()).getMemberlevel();
            if (memberlevel.equals("VIP"))
            {
                bill.setDiscountAmount(totalAmount.multiply(new BigDecimal("0.3")));
            }
            else if (memberlevel.equals("SVIP"))
            {
                bill.setDiscountAmount(totalAmount.multiply(new BigDecimal("0.5")));
            }
            bill.setPayableAmount(totalAmount);
            bill.setPaidAmount(BigDecimal.ZERO);
            bill.setPaymentStatus("UNPAID");
            bill.setRemark("处方生成收费单");
            bill.setCreateTime(LocalDateTime.now());

            billMapper.insert(bill);

            //创建收费明细
            //1. 预约费明细（仅限有预约的就诊）
            if (AppointmentAmount.compareTo(BigDecimal.ZERO) > 0) {
                BillItem appointmentItem = new BillItem();
                appointmentItem.setBillId(bill.getId());
                appointmentItem.setItemType(BillItemTypeEnum.APPOINTMENT.getCode());
                appointmentItem.setItemName(BillItemTypeEnum.APPOINTMENT.getName());
                appointmentItem.setUnitPrice(AppointmentAmount);
                appointmentItem.setQuantity(1);
                appointmentItem.setTotalPrice(AppointmentAmount);
                appointmentItem.setCreateTime(LocalDateTime.now());
                billItemMapper.insert(appointmentItem);
            }

            //2. 医生诊疗费明细
            BillItem consultationItem = new BillItem();
            consultationItem.setBillId(bill.getId());
            consultationItem.setItemType(BillItemTypeEnum.CONSULTATION.getCode());
            consultationItem.setItemName(BillItemTypeEnum.CONSULTATION.getName());
            consultationItem.setUnitPrice(ConsultationAmount);
            consultationItem.setQuantity(1);
            consultationItem.setTotalPrice(ConsultationAmount);
            consultationItem.setCreateTime(LocalDateTime.now());
            billItemMapper.insert(consultationItem);

            //3. 药品费明细
            if (PrescriptionAmount.compareTo(BigDecimal.ZERO) > 0) {
                BillItem medicineItem = new BillItem();
                medicineItem.setBillId(bill.getId());
                medicineItem.setItemType(BillItemTypeEnum.MEDICINE.getCode());
                medicineItem.setItemName(BillItemTypeEnum.MEDICINE.getName());
                medicineItem.setRelatedId(prescription.getId());
                medicineItem.setUnitPrice(PrescriptionAmount);
                medicineItem.setQuantity(1);
                medicineItem.setTotalPrice(PrescriptionAmount);
                medicineItem.setCreateTime(LocalDateTime.now());
                billItemMapper.insert(medicineItem);
            }

            //4. 检验费明细
            if (CheckAmount.compareTo(BigDecimal.ZERO) > 0) {
                BillItem inspectionItem = new BillItem();
                inspectionItem.setBillId(bill.getId());
                inspectionItem.setItemType(BillItemTypeEnum.INSPECTION.getCode());
                inspectionItem.setItemName(BillItemTypeEnum.INSPECTION.getName());
                inspectionItem.setUnitPrice(CheckAmount);
                inspectionItem.setQuantity(1);
                inspectionItem.setTotalPrice(CheckAmount);
                inspectionItem.setCreateTime(LocalDateTime.now());
                billItemMapper.insert(inspectionItem);
            }

            log.info("收费单创建成功：{}，总金额：{}", billNo, totalAmount);

            if (totalAmount.intValue()>500)
            {
                String level="VIP";
                petOwnerMapper.updatebyid(consultation.getOwnerId(),level);
            } else if (totalAmount.intValue()>1000)
            {
                String level="SVIP";
                petOwnerMapper.updatebyid(consultation.getOwnerId(),level);
            }
            return Result.success(billNo);
        } catch (Exception e) {
            log.error("创建收费单失败", e);
            throw new RuntimeException("创建收费单失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> settleBill(SettleBillDto dto) {
        Bill bill = billMapper.selectByBillNo(dto.getBillNo());
        if (bill == null) {
            return Result.fail("收费单不存在: " + dto.getBillNo());
        }
        if (bill.getPaymentStatus().equals("PAID")) {
            return Result.fail("该收费单已结算");
        }
        BigDecimal discount = dto.getDiscountAmount() == null ? BigDecimal.ZERO : dto.getDiscountAmount();
        BigDecimal payable = bill.getTotalAmount().subtract(discount);
        if (payable.compareTo(BigDecimal.ZERO) < 0) {
            payable = BigDecimal.ZERO;
        }
        bill.setDiscountAmount(discount);
        bill.setPayableAmount(payable);
        bill.setPaidAmount(payable);
        bill.setPaymentStatus("PAID");
        bill.setPaymentMethod(dto.getPaymentMethod());
        bill.setCashierId(SecurityContextUtil.getCurrentUserId());
        bill.setPayTime(LocalDateTime.now());
        bill.setRemark(dto.getRemark());
        billMapper.updateById(bill);

        return Result.success();
    }

    private void clearIncomeStatsCache() {
        cacheService.deleteByPattern("stats:*");
        log.info("收费单结算后批量删除对应缓存");
    }

    @Override
    public Result<BillDetailVo> getBillDetail(String billNo) {
        Bill bill = billMapper.selectByBillNo(billNo);
        if (bill == null) {
            return Result.fail("收费单不存在: " + billNo);
        }
        List<BillItem> items = billItemMapper.selectList(
                new QueryWrapper<BillItem>()
                .eq("bill_id", bill.getId()));
        BillDetailVo vo = new BillDetailVo();
        vo.setBill(bill);
        vo.setItems(items);
        return Result.success(vo);
    }

    @Override
    public Result<BillDetailVo> getBillByConsultationNo(String consultationNo) {
        Long currentUserId = SecurityContextUtil.getCurrentUserId();
        String userType = SecurityContextUtil.getCurrentUserType();
        
        Consultation consultation = consultationMapper.selectByConsultationNo(consultationNo);
        if (consultation == null) {
            return Result.fail("就诊记录不存在: " + consultationNo);
        }
        
        //员工可以查看所有账单，宠物主人只能查看自己的账单
        if ("OWNER".equals(userType) && !consultation.getOwnerId().equals(currentUserId)) {
            return Result.fail("无权查看此账单");
        }

        Bill bill = billMapper.selectByConsultationId(consultation.getId());
        if (bill == null) {
            return Result.fail("该就诊记录无账单");
        }

        List<BillItem> items = billItemMapper.selectList(
                new QueryWrapper<BillItem>()
                .eq("bill_id", bill.getId()));
        BillDetailVo vo = new BillDetailVo();
        vo.setBill(bill);
        vo.setItems(items);
        return Result.success(vo);
    }

    @Override
    public PageResult<Bill> getTodayWaitBill() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);
        Page<Bill> page = new Page<>(1, 10);
        QueryWrapper<Bill> wrapper = new QueryWrapper<Bill>()
                .eq("payment_status", "UNPAID")
                .ge("create_time", startOfDay)
                .le("create_time", endOfDay);
        Page<Bill> result = billMapper.selectPage(page, wrapper);
        return new PageResult<>(
                result.getTotal(),
                (int) result.getPages(),
                result.getRecords());
    }
}
