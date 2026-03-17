package zjc.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import zjc.Vo.PageResult;
import zjc.dto.AlertHandleDTO;
import zjc.entity.InventoryAlert;
import zjc.vo.AlertStatsVo;
import zjc.vo.InventoryAlertVo;

public interface InventoryAlertService {

    void createAlert(InventoryAlert alert);

    PageResult<InventoryAlertVo> getAlertList(Integer pageNum, Integer pageSize, String alertType, String status);

    void handleAlert(AlertHandleDTO dto);

    AlertStatsVo getAlertStats();

    void checkStockAlert();

    void checkExpiredInventory();
}
