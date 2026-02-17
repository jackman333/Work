package zjc.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import zjc.dto.InventoryDeductDTO;
import zjc.entity.Inventory;
import zjc.entity.InventoryRecord;
import zjc.mapper.InventoryMapper;
import zjc.mapper.InventoryRecordMapper;
import zjc.service.InventoryService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
     * 检查库存是否充足
     */
    @Override
    public boolean checkStock(Long medicineId, Integer requiredQuantity) {
        // 查询所有可用批次的总库存
        List<Inventory> batches = inventoryMapper.selectAvailableBatches(medicineId);
        int totalStock = batches.stream().mapToInt(Inventory::getQuantity).sum();
        return totalStock >= requiredQuantity;
    }

    /**
     * 扣减库存（先进先出策略）
     * REQUIRES_NEW：独立事务，确保库存扣减记录不丢失
     */
    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    public List<InventoryDeductDTO> deductInventory(Long medicineId, Integer requiredQuantity,
                                                    Long relatedId, String relatedType,
                                                    Long operatorId) {
        List<InventoryDeductDTO> result = new ArrayList<>();
        int remainingQuantity = requiredQuantity;

        // 1. 查询可用库存批次（按先进先出排序，并锁定行）
        List<Inventory> batches = inventoryMapper.selectAvailableBatches(medicineId);

        if (batches.isEmpty()) {
            throw new RuntimeException("药品ID：" + medicineId + " 无可用库存");
        }

        // 2. 按批次扣减库存
        for (Inventory batch : batches) {
            if (remainingQuantity <= 0) break;

            // 计算本次扣减数量
            int deductQty = Math.min(remainingQuantity, batch.getQuantity());

            // 乐观锁扣减库存
//            int affected = inventoryMapper.deductStock(
//                    batch.getId(),
//                    deductQty,
//                    batch.getVersion()
//            );
//            if (affected == 0) {
//                // 乐观锁冲突，可能是并发导致
//                log.warn("库存扣减乐观锁冲突，批次ID：{}，重试中...", batch.getId());
//                // 简单实现：抛出异常让上层重试（实际可用重试机制）
//                throw new RuntimeException("库存并发冲突，请重试");
//            }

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

            // 3. 记录库存流水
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
            throw new RuntimeException("药品ID：" + medicineId + " 库存不足，缺少：" + remainingQuantity);
        }

        return result;
    }
}
