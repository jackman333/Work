package zjc.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zjc.Vo.PageResult;
import zjc.dto.AlertHandleDTO;
import zjc.entity.Inventory;
import zjc.entity.InventoryAlert;
import zjc.entity.Medicine;
import zjc.enums.AlertStatus;
import zjc.enums.AlertType;
import zjc.exception.BusinessException;
import zjc.mapper.InventoryAlertMapper;
import zjc.mapper.InventoryMapper;
import zjc.service.InventoryAlertService;
import zjc.vo.AlertStatsVo;
import zjc.vo.InventoryAlertVo;
import zjc.websocket.WebSocketService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryAlertServiceImpl implements InventoryAlertService {

    private final InventoryAlertMapper inventoryAlertMapper;
    private final InventoryMapper inventoryMapper;
    private final WebSocketService webSocketService;

    @Override
    public void createAlert(InventoryAlert alert) {
        alert.setStatus(AlertStatus.PENDING.name());
        alert.setCreateTime(LocalDateTime.now());
        alert.setUpdateTime(LocalDateTime.now());
        inventoryAlertMapper.insert(alert);
        
        webSocketService.pushAlert(alert);
        
        log.info("创建库存预警：药品ID={}，类型={}", alert.getMedicineId(), alert.getAlertType());
    }

    @Override
    public PageResult<InventoryAlertVo> getAlertList(Integer pageNum, Integer pageSize, String alertType, String status) {
        Page<InventoryAlert> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<InventoryAlert> wrapper = new LambdaQueryWrapper<>();
        if (alertType != null && !alertType.isEmpty()) {
            wrapper.eq(InventoryAlert::getAlertType, alertType);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(InventoryAlert::getStatus, status);
        }
        wrapper.orderByDesc(InventoryAlert::getCreateTime);
        
        Page<InventoryAlert> result = inventoryAlertMapper.selectPage(page, wrapper);
        List<InventoryAlertVo> voList = result.getRecords().stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
        
        return new PageResult<>(
                result.getTotal(),
                (int) result.getPages(),
                voList);
    }

    /*
    * 处理库存预警
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleAlert(AlertHandleDTO dto) {
        InventoryAlert alert = inventoryAlertMapper.selectById(dto.getId());
        if (alert == null) {
            throw new BusinessException(404, "库存预警记录不存在");
        }
        if (AlertStatus.RESOLVED.name().equals(alert.getStatus())) {
            throw new BusinessException(400, "该库存预警已处理，无需重复操作");
        }
        inventoryAlertMapper.resolveAlert(dto.getId(), dto.getHandleRemark());
        log.info("处理库存预警：ID={}，备注={}", dto.getId(), dto.getHandleRemark());
    }

    /*
    * 库存预警统计
     */
    @Override
    public AlertStatsVo getAlertStats() {
        //获取库存预警统计数据
        List<Map<String, Object>> counts = inventoryAlertMapper.countByAlertType();

        AlertStatsVo statsVo = new AlertStatsVo();
        statsVo.setZeroStockCount(0);
        statsVo.setLowStockCount(0);
        statsVo.setExpiredCount(0);

        //遍历统计数据
        int total = 0;
        for (Map<String, Object> item : counts) {
            String type = (String) item.get("alert_type");
            int count = ((Number) item.get("count")).intValue();
            total += count;

            //设置统计数据
            if (AlertType.ZERO_STOCK.name().equals(type)) {
                statsVo.setZeroStockCount(count);
            } else if (AlertType.LOW_STOCK.name().equals(type)) {
                statsVo.setLowStockCount(count);
            } else if (AlertType.EXPIRED.name().equals(type)) {
                statsVo.setExpiredCount(count);
            }
        }
        statsVo.setTotalPendingCount(total);

        return statsVo;
    }

    /*
    * 库存预警检查（0库存+低库存）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkStockAlert() {
        log.info("开始执行库存预警检查...");

        List<Map<String, Object>> stockList = inventoryMapper.selectStockSummary();
        //遍历库存列表（药品）
        for (Map<String, Object> item : stockList) {
            Long medicineId = ((Number) item.get("medicine_id")).longValue();
            String medicineName = (String) item.get("medicine_name");
            Integer totalQuantity = ((Number) item.get("total_quantity")).intValue();
            String batchNo = (String) item.get("batch_no");
            LocalDate expiryDate = (LocalDate) item.get("expiry_date");
            //获取预警阈值（未设置则默认为10）
            Integer threshold = item.get("warning_threshold") != null ?
                    ((Number) item.get("warning_threshold")).intValue() : 10;
            //根据剩余库存设置预警类型
            AlertType alertType = null;
            if (totalQuantity == 0) {
                //药品是否入库判断
                Inventory inventory =inventoryMapper.selectById(medicineId);
                if (inventory != null){
                    alertType = AlertType.ZERO_STOCK;
                }
            } else if (totalQuantity < threshold) {
                alertType = AlertType.LOW_STOCK;
            }
            //判断是否存在相同类型的预警
            if (alertType != null) {
                int existingAlert = inventoryAlertMapper.countPendingAlert(medicineId, alertType.name());
                if (existingAlert > 0) {
                    //跳过当前药品
                    continue;
                }
                //创建0库存/低库存预警
                InventoryAlert alert = new InventoryAlert();
                alert.setMedicineId(medicineId);
                alert.setMedicineName(medicineName);
                alert.setAlertType(alertType.name());
                alert.setCurrentQuantity(totalQuantity);
                alert.setThresholdValue(threshold);
                alert.setBatchNo(batchNo);
                alert.setExpiryDate(expiryDate);
                createAlert(alert);
            }
        }

        AlertStatsVo stats = getAlertStats();
        webSocketService.pushAlertStats(
                stats.getZeroStockCount(), 
                stats.getLowStockCount(), 
                stats.getExpiredCount());

        log.info("库存预警检查完成");
    }

    /*
    * 过期库存检查（过期库存）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkExpiredInventory() {
        log.info("开始执行过期库存检查...");

        List<Inventory> expiredList = inventoryMapper.selectExpiredBatches();
        int alertCount = 0;
        for (Inventory inventory : expiredList) {
            int existingAlert = inventoryAlertMapper.countPendingAlert(
                    inventory.getMedicineId(), AlertType.EXPIRED.name());
            if (existingAlert > 0) {
                continue;
            }
            inventoryMapper.updateStatusToExpired(inventory.getId());

            Medicine medicine = inventoryMapper.getById(inventory.getMedicineId());
            String medicineName = medicine != null ? medicine.getMedicineName() : "未知药品";
            InventoryAlert alert = new InventoryAlert();
            alert.setMedicineId(inventory.getMedicineId());
            alert.setMedicineName(medicineName);
            alert.setAlertType(AlertType.EXPIRED.name());
            alert.setBatchNo(inventory.getBatchNo());
            alert.setExpiryDate(inventory.getExpiryDate());
            alert.setCurrentQuantity(inventory.getQuantity());
            createAlert(alert);
            alertCount++;
        }

        if (alertCount > 0) {
            webSocketService.pushCheckComplete("过期检查", alertCount);
        }

        log.info("过期库存检查完成，共处理{}条过期记录", expiredList.size());
    }

    /*
    * 转换库存预警为VO
     */
    private InventoryAlertVo convertToVo(InventoryAlert alert) {
        InventoryAlertVo vo = new InventoryAlertVo();
        BeanUtils.copyProperties(alert, vo);

        //设置预警类型描述
        try {
            AlertType type = AlertType.valueOf(alert.getAlertType());
            vo.setAlertTypeDesc(type.getDescription());
        } catch (Exception ignored) {
            vo.setAlertTypeDesc(alert.getAlertType());
        }
        //设置预警状态描述
        try {
            AlertStatus status = AlertStatus.valueOf(alert.getStatus());
            vo.setStatusDesc(status.getDescription());
        } catch (Exception ignored) {
            vo.setStatusDesc(alert.getStatus());
        }
        return vo;
    }
}
