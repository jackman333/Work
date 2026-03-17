package zjc.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import zjc.entity.InventoryAlert;
import zjc.enums.AlertType;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketService {

    private final AlertWebSocketHandler alertWebSocketHandler;
    private final ObjectMapper objectMapper;
    /*
    推送预警消息
     */
    public void pushAlert(InventoryAlert alert) {
        try {
            Map<String, Object> message = new HashMap<>();
            message.put("type", "INVENTORY_ALERT");
            message.put("id", alert.getId());
            message.put("alertType", alert.getAlertType());
            message.put("alertTypeDesc", getAlertTypeDesc(alert.getAlertType()));
            message.put("medicineId", alert.getMedicineId());
            message.put("medicineName", alert.getMedicineName());
            message.put("currentQuantity", alert.getCurrentQuantity());
            message.put("thresholdValue", alert.getThresholdValue());
            message.put("batchNo", alert.getBatchNo());
            message.put("expiryDate", alert.getExpiryDate());
            message.put("createTime", alert.getCreateTime());

            String json = objectMapper.writeValueAsString(message);
            alertWebSocketHandler.sendMessageToAll(json);
            log.info("推送预警消息成功：类型={}，药品={}", alert.getAlertType(), alert.getMedicineName());
        } catch (Exception e) {
            log.error("推送预警消息失败", e);
        }
    }
    /*
    推送预警统计
     */
    public void pushAlertStats(int zeroStockCount, int lowStockCount, int expiredCount) {
        try {
            Map<String, Object> message = new HashMap<>();
            message.put("type", "ALERT_STATS");
            message.put("zeroStockCount", zeroStockCount);
            message.put("lowStockCount", lowStockCount);
            message.put("expiredCount", expiredCount);
            message.put("totalPendingCount", zeroStockCount + lowStockCount + expiredCount);

            String json = objectMapper.writeValueAsString(message);
            alertWebSocketHandler.sendMessageToAll(json);
            log.info("推送预警统计成功");
        } catch (Exception e) {
            log.error("推送预警统计失败", e);
        }
    }
    /*
    推送检查完成通知
     */
    public void pushCheckComplete(String checkType, int alertCount) {
        try {
            Map<String, Object> message = new HashMap<>();
            message.put("type", "CHECK_COMPLETE");
            message.put("checkType", checkType);
            message.put("alertCount", alertCount);

            String json = objectMapper.writeValueAsString(message);
            alertWebSocketHandler.sendMessageToAll(json);
            log.info("推送检查完成通知：{}，新增预警{}条", checkType, alertCount);
        } catch (Exception e) {
            log.error("推送检查完成通知失败", e);
        }
    }

    private String getAlertTypeDesc(String alertType) {
        try {
            return AlertType.valueOf(alertType).getDescription();
        } catch (Exception e) {
            return alertType;
        }
    }
}
