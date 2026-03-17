package zjc.task;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import zjc.service.InventoryAlertService;
/*
 * 库存预警定时任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryAlertTask {

    private final InventoryAlertService inventoryAlertService;

    /**
     * 每日8点执行库存预警检查
     */
    @Scheduled(cron = "0 0 8 * * ?")
    public void checkStockAlert() {
        log.info("========== 开始执行库存预警定时任务 ==========");
        try {
            inventoryAlertService.checkStockAlert();
        } catch (Exception e) {
            log.error("库存预警定时任务执行失败", e);
        }
        log.info("========== 库存预警定时任务执行完成 ==========");
    }

    /**
     * 每日0点执行过期库存检查
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void checkExpiredInventory() {
        log.info("========== 开始执行过期库存检查定时任务 ==========");
        try {
            inventoryAlertService.checkExpiredInventory();
        } catch (Exception e) {
            log.error("过期库存检查定时任务执行失败", e);
        }
        log.info("========== 过期库存检查定时任务执行完成 ==========");
    }
}
