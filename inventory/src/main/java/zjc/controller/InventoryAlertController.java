package zjc.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import zjc.Vo.PageResult;
import zjc.annotation.Log;
import zjc.dto.AlertHandleDTO;
import zjc.result.Result;
import zjc.service.InventoryAlertService;
import zjc.vo.AlertStatsVo;
import zjc.vo.InventoryAlertVo;

@RestController
@RequestMapping("/inventory/alert")
@RequiredArgsConstructor
public class InventoryAlertController {

    private final InventoryAlertService inventoryAlertService;

    /*
    获取库存预警列表
     */
    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_NURSE')")
    public Result getAlertList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String alertType,
            @RequestParam(required = false) String status) {
        PageResult<InventoryAlertVo> pageResult =inventoryAlertService.getAlertList(pageNum, pageSize, alertType, status);
        return Result.success(pageResult);
    }

    /*
    处理库存预警
     */
    @Log(operation = "处理库存预警")
    @PutMapping("/handle")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_NURSE')")
    public Result<Void> handleAlert(@RequestBody AlertHandleDTO dto) {
        inventoryAlertService.handleAlert(dto);
        return Result.success();
    }

    /*
    获取库存预警统计信息
     */
    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_NURSE')")
    public Result<AlertStatsVo> getAlertStats() {
        return Result.success(inventoryAlertService.getAlertStats());
    }

    //----------------------------------------接口测试使用--------------------------------------------------
    /*
    手动检查库存预警
     */
    @PostMapping("/check/stock")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Result<Void> manualCheckStock() {
        inventoryAlertService.checkStockAlert();
        return Result.success();
    }

    /*
    手动检查过期库存
     */
    @PostMapping("/check/expired")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public Result<Void> manualCheckExpired() {
        inventoryAlertService.checkExpiredInventory();
        return Result.success();
    }
}
