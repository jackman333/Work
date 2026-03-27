package zjc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import zjc.annotation.Log;
import zjc.dto.InventoryInboundDTO;
import zjc.result.Result;
import zjc.service.InventoryService;
/*
仓库操作
 */
@RestController
@RequestMapping("/inventory")
public class InventoryController {
    @Autowired
    private InventoryService inventoryService;
    /*
    入库
     */
    @Log(operation = "药品入库操作")
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @PostMapping("/inbound")
    public Result<Long> inbound(@RequestBody InventoryInboundDTO dto) {
        return inventoryService.inbound(dto);
    }

    /*
     * 护士查询今日药品入库次数
     */
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @GetMapping("nurse/get/todaydrug")
    public Result getTodayDrug() {
        return inventoryService.getTodayDrug();
    }
}
