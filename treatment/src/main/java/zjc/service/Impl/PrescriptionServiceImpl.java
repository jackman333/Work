package zjc.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zjc.dto.InventoryDeductDTO;
import zjc.dto.PrescriptionDTO;
import zjc.entity.Consultation;
import zjc.entity.Medicine;
import zjc.entity.Prescription;
import zjc.entity.PrescriptionItem;
import zjc.exception.BusinessException;
import zjc.mapper.ConsultationMapper;
import zjc.mapper.PrescriptionItemMapper;
import zjc.mapper.PrescriptionMapper;
import zjc.result.Result;
import zjc.service.ConsultationService;
import zjc.service.InventoryService;
import zjc.service.PrescriptionService;
import zjc.utils.OrderNoGenerator;
import zjc.utils.SecurityContextUtil;
import zjc.vo.PrescriptionDetailVo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrescriptionServiceImpl extends ServiceImpl<PrescriptionMapper, Prescription>
        implements PrescriptionService {

    private final PrescriptionItemMapper prescriptionItemMapper;
    private final InventoryService inventoryService;
    private final ConsultationService consultationService;
    private final ConsultationMapper consultationMapper;
    private final PrescriptionMapper prescriptionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> createPrescription(PrescriptionDTO dto) {
        Long doctorId = SecurityContextUtil.getCurrentUserId();
        log.info("开始开具处方，就诊单号：{}，医生ID：{}", dto.getConsultationNo(), doctorId);

        Consultation consultation = consultationMapper.selectByConsultationNo(dto.getConsultationNo());
        if (consultation == null) {
            throw new BusinessException(400, "就诊记录不存在: " + dto.getConsultationNo());
        }

        String prescriptionNo = OrderNoGenerator.generate("P");

        Prescription prescription = new Prescription();
        prescription.setPrescriptionNo(prescriptionNo);
        prescription.setConsultationId(consultation.getId());
        prescription.setPetId(consultation.getPetId());
        prescription.setDoctorId(consultation.getDoctorId());
        prescription.setDiagnosis(dto.getDiagnosis());
        prescription.setUsageAdvice(dto.getUsageAdvice());
        prescription.setStatus("ISSUED");
        prescription.setIssueTime(LocalDateTime.now());
        prescription.setTotalAmount(BigDecimal.ZERO);

        this.save(prescription);

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<PrescriptionItem> itemList = new ArrayList<>();
        int sortOrder = 0;

        for (PrescriptionDTO.PrescriptionItemDTO itemDTO : dto.getItems()) {
            List<InventoryDeductDTO> deductList = inventoryService.deductInventory(
                    itemDTO.getMedicineId(),
                    itemDTO.getQuantity(),
                    prescription.getId(),
                    "PRESCRIPTION",
                    consultation.getDoctorId()
            );

            if (CollectionUtils.isEmpty(deductList)) {
                throw new BusinessException(400, "药品库存扣减失败，药品ID：" + itemDTO.getMedicineId());
            }

            Medicine medicine = inventoryService.getById(itemDTO.getMedicineId());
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

        if (!itemList.isEmpty()) {
            for (PrescriptionItem item : itemList) {
                prescriptionItemMapper.insert(item);
            }
        }

        prescription.setTotalAmount(totalAmount);
        this.updateById(prescription);
        consultationService.UpdateStatus(consultation.getId());

        log.info("处方开具成功，单号：{}，总金额：{}", prescriptionNo, totalAmount);
        return Result.success(prescriptionNo);
    }

    @Override
    public PrescriptionDetailVo getPrescriptionByConsultationNo(String consultationNo) {
        Long ownerId = SecurityContextUtil.getCurrentUserId();
        
        Consultation consultation = consultationMapper.selectByConsultationNo(consultationNo);
        if (consultation == null) {
            throw new BusinessException(400, "就诊记录不存在: " + consultationNo);
        }
        
        if (!consultation.getOwnerId().equals(ownerId)) {
            throw new BusinessException(403, "无权查看此处方");
        }

        Prescription prescription = prescriptionMapper.selectByConsultationId(consultation.getId());
        if (prescription == null) {
            throw new BusinessException(400, "该就诊记录无处方");
        }

        List<PrescriptionItem> items = prescriptionItemMapper.selectList(
                new QueryWrapper<PrescriptionItem>()
                        .eq("prescription_id", prescription.getId()));

        PrescriptionDetailVo vo = new PrescriptionDetailVo();
        vo.setPrescriptionNo(prescription.getPrescriptionNo());
        vo.setConsultationNo(consultationNo);
        vo.setDiagnosis(prescription.getDiagnosis());
        vo.setUsageAdvice(prescription.getUsageAdvice());
        vo.setTotalAmount(prescription.getTotalAmount());
        vo.setStatus(prescription.getStatus());
        vo.setIssueTime(prescription.getIssueTime());

        List<PrescriptionDetailVo.PrescriptionItemVo> itemVos = items.stream().map(item -> {
            PrescriptionDetailVo.PrescriptionItemVo itemVo = new PrescriptionDetailVo.PrescriptionItemVo();
            itemVo.setMedicineName(item.getMedicineName());
            itemVo.setSpecification(item.getSpecification());
            itemVo.setDosage(item.getDosage());
            itemVo.setQuantity(item.getQuantity());
            itemVo.setUnit(item.getUnit());
            itemVo.setUnitPrice(item.getUnitPrice());
            itemVo.setTotalPrice(item.getTotalPrice());
            return itemVo;
        }).collect(Collectors.toList());

        vo.setItems(itemVos);
        return vo;
    }
}
