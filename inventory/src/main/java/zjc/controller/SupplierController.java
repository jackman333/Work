package zjc.controller;

import jdk.dynalink.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import zjc.Vo.PageResult;
import zjc.annotation.Log;
import zjc.entity.Supplier;
import zjc.result.Result;
import zjc.service.SupplierService;

import java.util.List;
/*
供应商操作
 */
@RestController
@RequestMapping("/inventory/supplier")
public class SupplierController {
    @Autowired
    private SupplierService supplierService;

    /*
    创建供应商
     */
    @Log(operation="创建供应商")
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @PostMapping
    public Result<Long> create(@RequestBody Supplier supplier) {
        return supplierService.create(supplier);
    }

    /*
    修改供应商
     */
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @PutMapping
    public Result<Void> update(@RequestBody Supplier supplier) {
        return supplierService.updateSupplier(supplier);
    }

    /*
    删除供应商
     */
    @Log(operation="删除供应商")
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return supplierService.deleteSupplier(id);
    }

    /*
    查询供应商
     */
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @GetMapping("/{id}")
    public Result<Supplier> get(@PathVariable Long id) {
        return supplierService.getById(id);
    }

    /*
    查询所有供应商
     */
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @GetMapping("/list")
    public Result<PageResult<Supplier>> list(
            @RequestParam(defaultValue = "1") Integer pageNum, // 默认第1页
            @RequestParam(defaultValue = "10") Integer pageSize // 默认每页10条
    ) {
        Result pageResult = supplierService.listAll(pageNum, pageSize);
        return pageResult;
    }
}
