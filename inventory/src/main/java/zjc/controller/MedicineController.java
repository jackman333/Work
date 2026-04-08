package zjc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import zjc.Vo.PageResult;
import zjc.annotation.Log;
import zjc.entity.Medicine;
import zjc.result.Result;
import zjc.service.MedicineService;

@RestController
@RequestMapping("/inventory/medicine")
public class MedicineController {
    @Autowired
    private MedicineService medicineService;
    /*
    创建药品
     */
    @Log(operation = "创建药品")
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @PostMapping
    public Result<Long> create(@RequestBody Medicine medicine) {
        return medicineService.create(medicine);
    }
    /*
    修改药品
     */
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @PutMapping
    public Result<Void> update(@RequestBody Medicine medicine) {
        return medicineService.update(medicine);
    }
    /*
    删除药品
     */
    @Log(operation = "删除药品")
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return medicineService.delete(id);
    }
    /*
    查询药品
     */
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @GetMapping("/{id}")
    public Result<Medicine> getById(@PathVariable Long id) {
        return medicineService.getById(id);
    }
    /*
    查询所有药品
     */
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @GetMapping("/list")
    public Result<PageResult<Medicine>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String medicineName,
            @RequestParam(required = false) Long categoryId
    ) {
        return medicineService.listAll(pageNum, pageSize, medicineName, categoryId);
    }
}
