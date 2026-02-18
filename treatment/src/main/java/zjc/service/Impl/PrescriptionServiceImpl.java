package zjc.service.Impl;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zjc.dto.InventoryDeductDTO;
import zjc.dto.PrescriptionDTO;
import zjc.entity.Consultation;
import zjc.entity.Medicine;
import zjc.entity.Prescription;
import zjc.entity.PrescriptionItem;
import zjc.mapper.PrescriptionItemMapper;
import zjc.mapper.PrescriptionMapper;
import zjc.result.Result;
import zjc.service.ConsultationService;
import zjc.service.InventoryService;
import zjc.service.PrescriptionService;
import zjc.utils.SecurityContextUtil;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 处方服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PrescriptionServiceImpl extends ServiceImpl<PrescriptionMapper, Prescription>
        implements PrescriptionService {

    private final PrescriptionItemMapper prescriptionItemMapper;
    private final InventoryService inventoryService;
    private final ConsultationService consultationService;


    /**
     * 开具处方并扣减库存
     * 使用@Transactional保证事务一致性
     */

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> createPrescription(PrescriptionDTO dto) {
        Long doctorId = SecurityContextUtil.getCurrentUserId();
        log.info("开始开具处方，就诊ID：{}，医生ID：{}", dto.getConsultationId(),doctorId);
        try {
            // 1. 预占库存检查（先检查所有药品库存是否充足）
//            for (PrescriptionDTO.PrescriptionItemDTO itemDTO : dto.getItems()) {
//                boolean sufficient = inventoryService.checkStock(itemDTO.getMedicineId(), itemDTO.getQuantity());
//                if (!sufficient) {
//                    return Result.fail("药品ID：" + itemDTO.getMedicineId() + " 库存不足");
//                }
//            }

            // 2. 生成处方单号
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
            String dateStr = sdf.format(new Date());
            String randomNum = String.format("%03d", new Random().nextInt(999));
            String prescriptionNo = "P" + dateStr + randomNum;

            // 3. 创建处方主表
            Prescription prescription = new Prescription();
            prescription.setPrescriptionNo(prescriptionNo);
            prescription.setConsultationId(dto.getConsultationId());
            Consultation consultation = consultationService.getById(dto.getConsultationId());
            prescription.setPetId(consultation.getPetId());
            prescription.setDoctorId(consultation.getDoctorId());
            prescription.setDiagnosis(dto.getDiagnosis());
            prescription.setUsageAdvice(dto.getUsageAdvice());
            prescription.setStatus("ISSUED");
            prescription.setIssueTime(LocalDateTime.now());
            prescription.setTotalAmount(BigDecimal.ZERO); // 先设为0，后面计算

            this.save(prescription);

            // 4. 处理处方明细并扣减库存
            BigDecimal totalAmount = BigDecimal.ZERO;
            List<PrescriptionItem> itemList = new ArrayList<>();
            int sortOrder = 0;

            for (PrescriptionDTO.PrescriptionItemDTO itemDTO : dto.getItems()) {
                // 4.1 扣减库存（先进先出）
                List<InventoryDeductDTO> deductList = inventoryService.deductInventory(
                        itemDTO.getMedicineId(),
                        itemDTO.getQuantity(),
                        prescription.getId(),
                        "PRESCRIPTION",
                        consultation.getDoctorId()
                );

                if (CollectionUtils.isEmpty(deductList)) {
                    throw new RuntimeException("药品库存扣减失败，药品ID：" + itemDTO.getMedicineId());
                }

                Medicine medicine =inventoryService.getById(itemDTO.getMedicineId());
                // 4.2 创建处方明细（按批次拆分）
                for (InventoryDeductDTO deduct : deductList) {
                    PrescriptionItem item = new PrescriptionItem();
                    item.setPrescriptionId(prescription.getId());
                    item.setMedicineId(itemDTO.getMedicineId());
                    item.setInventoryId(deduct.getInventoryId());

                    item.setMedicineName(medicine.getMedicineName());
                    item.setSpecification(medicine.getSpecification());

                    item.setDosage(itemDTO.getDosage());
                    item.setQuantity(deduct.getDeductQuantity());
                    item.setUnit(itemDTO.getUnit());
                    item.setUnitPrice(deduct.getUnitPrice());
                    item.setTotalPrice(deduct.getTotalPrice());
                    item.setSortOrder(sortOrder++);
                    item.setStatus("PENDING");

                    itemList.add(item);
                    totalAmount = totalAmount.add(deduct.getTotalPrice());
                }
            }

            // 5. 批量保存处方明细
            if (!itemList.isEmpty()) {
                for (PrescriptionItem item : itemList) {
                    prescriptionItemMapper.insert(item);
                }
            }

            // 6. 更新处方总金额
            prescription.setTotalAmount(totalAmount);
            this.updateById(prescription);
            // 更新诊疗状态
            consultationService.UpdateStatus(dto.getConsultationId());

            log.info("处方开具成功，单号：{}，总金额：{}", prescriptionNo, totalAmount);
            return Result.success(prescriptionNo);

        } catch (Exception e) {
            log.error("开具处方失败", e);
            throw new RuntimeException("开具处方失败：" + e.getMessage());
        }
    }
}
