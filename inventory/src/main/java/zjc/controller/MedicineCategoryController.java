package zjc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import zjc.Vo.PageResult;
import zjc.annotation.Log;
import zjc.entity.MedicineCategory;
import zjc.result.Result;
import zjc.service.MedicineCategoryService;

@RestController
@RequestMapping("/inventory/medicine-category")
public class MedicineCategoryController {
    @Autowired
    private MedicineCategoryService medicineCategoryService;
    /**
     * 新增分类
     */
    @Log(operation = "新增分类")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping
    public Result<Long> create(@RequestBody MedicineCategory medicineCategory) {
        return medicineCategoryService.create(medicineCategory);
    }
    /**
     * 修改分类
     */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping
    public Result<Void> update(@RequestBody MedicineCategory medicineCategory) {
        return medicineCategoryService.update(medicineCategory);
    }
    /**
     * 删除分类
     */
    @Log(operation = "删除分类")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return medicineCategoryService.delete(id);
    }
    /**
     * 根据ID查询分类
     */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/{id}")
    public Result<MedicineCategory> getById(@PathVariable Long id) {
        return medicineCategoryService.getById(id);
    }
    /**
     * 查询分类列表
     */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/list")
    public Result<PageResult<MedicineCategory>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        return medicineCategoryService.listAll(pageNum, pageSize);
    }
}
