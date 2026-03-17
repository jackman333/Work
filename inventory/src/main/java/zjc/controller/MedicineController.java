package zjc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import zjc.Vo.PageResult;
import zjc.entity.Medicine;
import zjc.result.Result;
import zjc.service.MedicineService;

@RestController
@RequestMapping("/inventory/medicine")
public class MedicineController {
    @Autowired
    private MedicineService medicineService;

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PostMapping
    public Result<Long> create(@RequestBody Medicine medicine) {
        return medicineService.create(medicine);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping
    public Result<Void> update(@RequestBody Medicine medicine) {
        return medicineService.update(medicine);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        return medicineService.delete(id);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/{id}")
    public Result<Medicine> getById(@PathVariable Long id) {
        return medicineService.getById(id);
    }

    @PreAuthorize("hasRole('ROLE_ADMIN')")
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
