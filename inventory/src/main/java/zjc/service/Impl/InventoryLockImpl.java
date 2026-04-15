package zjc.service.Impl;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import zjc.dto.InventoryDeductDTO;
import zjc.exception.BusinessException;
import zjc.service.InventoryService;

import java.util.List;
import java.util.concurrent.TimeUnit;
/*
分布式锁确保库存扣减并发安全-----已废弃
 */
@Component
public class InventoryLockImpl {
    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private InventoryService inventoryService;
    public List<InventoryDeductDTO> InventoryLock(Long medicineId, Integer requiredQuantity,
                                                   Long relatedId, String relatedType,
                                                   Long operatorId){

        // 1. 定义分布式锁key：精准锁定单个药品
        String lockKey = "inventory:deduct:medicine_" + medicineId;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            // 2. 获取锁：等待10秒，持有锁30秒（可根据业务调整）
            boolean locked = lock.tryLock(10, 30, TimeUnit.SECONDS);
            if (!locked) {
                throw new BusinessException(429, "当前扣减库存的请求过多，请稍后重试");
            }
            // 3. 加锁后执行库存扣减逻辑（先进先出）
            List<InventoryDeductDTO> deductList =inventoryService.deductInventory(medicineId, requiredQuantity, relatedId, relatedType, operatorId);
            return deductList;

        }catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException(500, "获取库存锁失败，请重试");
        } finally {
            // 5. 释放锁（必须在finally中，防止死锁）
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}


