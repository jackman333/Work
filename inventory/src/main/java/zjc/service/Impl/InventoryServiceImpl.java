package zjc.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import zjc.dto.InventoryDeductDTO;
import zjc.dto.InventoryInboundDTO;
import zjc.entity.Inventory;
import zjc.entity.InventoryRecord;
import zjc.entity.Medicine;
import zjc.exception.BusinessException;
import zjc.mapper.InventoryMapper;
import zjc.mapper.InventoryRecordMapper;
import zjc.service.InventoryService;
import zjc.result.Result;
import zjc.utils.OrderNoGenerator;
import zjc.utils.SecurityContextUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 库存服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryServiceImpl extends ServiceImpl<InventoryMapper, Inventory>
        implements InventoryService {

    private final InventoryRecordMapper inventoryRecordMapper;
    private final InventoryMapper inventoryMapper;

    /**
     * 扣减库存（先进先出策略）
     *
     */
    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    public List<InventoryDeductDTO> deductInventory(Long medicineId, Integer requiredQuantity,
                                                    Long relatedId, String relatedType,
                                                    Long operatorId) {
        List<InventoryDeductDTO> result = new ArrayList<>();
        int remainingQuantity = requiredQuantity;
            /*
            执行库存扣减逻辑（按先进先出排序，并通过行锁防止并发问题）
             */
            //
            // 查询可用库存批次----重新检查库存
            List<Inventory> batches = inventoryMapper.selectAvailableBatches(medicineId);

            if (batches.isEmpty()) {
                throw new BusinessException(400, "药品ID：" + medicineId + " 无可用库存，请先入库");
            }

            // 按批次扣减库存
            for (Inventory batch : batches) {
                if (remainingQuantity <= 0) break;

                // 计算本次扣减数量
                int deductQty = Math.min(remainingQuantity, batch.getQuantity());

                //扣减库存
                int updatedRows =inventoryMapper.deductStock(batch.getId(), deductQty);
                if (updatedRows != 1)
                {
                    throw new BusinessException(500, "库存扣减失败，请稍后重试");
                }

                // 计算金额
                BigDecimal unitPrice = batch.getPurchasePrice() != null ?
                        batch.getPurchasePrice() : BigDecimal.ZERO;
                BigDecimal totalPrice = unitPrice.multiply(new BigDecimal(deductQty));

                // 记录扣减结果
                InventoryDeductDTO deductDTO = InventoryDeductDTO.builder()
                        .inventoryId(batch.getId())
                        .batchNo(batch.getBatchNo())
                        .deductQuantity(deductQty)
                        .unitPrice(unitPrice)
                        .totalPrice(totalPrice)
                        .beforeStock(batch.getQuantity())
                        .afterStock(batch.getQuantity() - deductQty)
                        .build();

                result.add(deductDTO);

                // 记录库存流水
                InventoryRecord record = new InventoryRecord();
                record.setRecordType("OUTBOUND");
                record.setMedicineId(medicineId);
                record.setBatchId(batch.getId());
                record.setQuantity(-deductQty); // 出库为负数
                record.setBeforeStock(batch.getQuantity());
                record.setAfterStock(batch.getQuantity() - deductQty);
                record.setRelatedId(relatedId);
                record.setRelatedType(relatedType);
                record.setOperatorId(operatorId);
                record.setRemark("处方出库，批次：" + batch.getBatchNo());
                record.setCreateTime(LocalDateTime.now());

                inventoryRecordMapper.insert(record);

                remainingQuantity -= deductQty;
                log.info("库存扣减成功，批次：{}，数量：{}，剩余待扣：{}",
                        batch.getBatchNo(), deductQty, remainingQuantity);
            }

            if (remainingQuantity > 0) {
                throw new BusinessException(400, "药品ID：" + medicineId + " 库存不足，缺少数量：" + remainingQuantity);
            }

            return result;
    }

    @Override
    public Medicine getById(Long medicineId) {
        Medicine medicine = inventoryMapper.getById(medicineId);
        return medicine;
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Long> inbound(InventoryInboundDTO dto) {
        if (dto.getQuantity() == null || dto.getQuantity() <= 0) {
            return Result.fail("入库数量必须大于0");
        }
        if (dto.getMedicineCode() == null || dto.getMedicineCode().isEmpty()) {
            return Result.fail("药品编码不能为空");
        }

        Long medicineId = inventoryMapper.selectMedicineIdByCode(dto.getMedicineCode());
        if (medicineId == null) {
            return Result.fail("药品不存在，编码：" + dto.getMedicineCode());
        }

        String batchNo = OrderNoGenerator.generate("BNV");

        Inventory exists = inventoryMapper.selectByMedicineAndBatch(medicineId, batchNo);
        if (exists != null) {
            return Result.fail("该药品批次号已存在");
        }

        Inventory inventory = new Inventory();
        inventory.setMedicineId(medicineId);
        inventory.setBatchNo(batchNo);
        inventory.setSupplierId(dto.getSupplierId());
        inventory.setQuantity(dto.getQuantity());
        inventory.setProductionDate(dto.getProductionDate());
        inventory.setExpiryDate(dto.getExpiryDate());
        inventory.setPurchasePrice(dto.getPurchasePrice());
        inventory.setWarehouseLocation(dto.getWarehouseLocation());
        inventory.setStatus("NORMAL");
        inventory.setCreateTime(LocalDateTime.now());
        inventory.setUpdateTime(LocalDateTime.now());
        inventoryMapper.insert(inventory);

        InventoryRecord record = new InventoryRecord();
        record.setRecordType("INBOUND");
        record.setMedicineId(medicineId);
        record.setBatchId(inventory.getId());
        record.setQuantity(dto.getQuantity());
        record.setBeforeStock(0);
        record.setAfterStock(dto.getQuantity());
        record.setRelatedId(inventory.getId());
        record.setRelatedType(dto.getRelatedType());
        record.setOperatorId(SecurityContextUtil.getCurrentUserId());
        record.setRemark(dto.getRemark());
        record.setCreateTime(LocalDateTime.now());
        inventoryRecordMapper.insert(record);
        return Result.success(inventory.getId());
    }
    /*
    获取今日库存入库次数
     */
    @Override
    public Result getTodayDrug() {
        Long count=inventoryRecordMapper.selectbydate(LocalDateTime.now());
        return Result.success(count);

    }

    @Override
    public List<Map<String, Object>> getAvailableMedicines() {
        return inventoryMapper.selectAvailableMedicines();
    }
}
