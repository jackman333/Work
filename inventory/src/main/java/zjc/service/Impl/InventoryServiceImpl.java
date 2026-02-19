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
import zjc.mapper.InventoryMapper;
import zjc.mapper.InventoryRecordMapper;
import zjc.service.InventoryService;
import zjc.result.Result;
import zjc.utils.SecurityContextUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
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
    private final RedissonClient redissonClient;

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

        // 1. 定义分布式锁key：精准锁定单个药品
        String lockKey = "inventory:deduct:medicine_" + medicineId;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            // 2. 获取锁：等待10秒，持有锁30秒（可根据业务调整）
            boolean locked = lock.tryLock(10, 30, TimeUnit.SECONDS);
            if (!locked) {
                throw new RuntimeException("当前扣减库存的请求过多，请稍后重试");
            }

            // 3. 加锁后执行库存扣减逻辑（先进先出）
            // 【核心】此处必须重新检查库存（因为获取锁前的检查可能已失效）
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

                //扣减库存
                inventoryMapper.deductStock(batch.getId(), deductQty);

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
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("获取库存锁失败", e);
        } finally {
            // 5. 释放锁（必须在finally中，防止死锁）
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public Medicine getById(Long medicineId) {
        Medicine medicine = inventoryMapper.getById(medicineId);
        return medicine;
    }
    /*
    药品入库
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Long> inbound(InventoryInboundDTO dto) {
        /*
        参数校验
         */
        if (dto.getQuantity() == null || dto.getQuantity() <= 0) {
            return Result.fail("入库数量必须大于0");
        }
        if (dto.getMedicineId() == null) {
            return Result.fail("药品ID不能为空");
        }
        if (dto.getBatchNo() == null || dto.getBatchNo().isEmpty()) {
            return Result.fail("批次号不能为空");
        }
        Inventory exists = inventoryMapper.selectByMedicineAndBatch(dto.getMedicineId(), dto.getBatchNo());
        if (exists != null) {
            return Result.fail("该药品批次号已存在");
        }

        //插入库存主表
        Inventory inventory = new Inventory();
        inventory.setMedicineId(dto.getMedicineId());
        inventory.setBatchNo(dto.getBatchNo());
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


        // 记录库存流水
        InventoryRecord record = new InventoryRecord();
        record.setRecordType("INBOUND");
        record.setMedicineId(dto.getMedicineId());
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
}
