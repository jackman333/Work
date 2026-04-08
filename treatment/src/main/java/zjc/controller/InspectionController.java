package zjc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import zjc.Vo.PageResult;
import zjc.entity.InspectionCategory;
import zjc.entity.InspectionPrice;
import zjc.result.Result;
import zjc.service.InspectionCategoryService;
import zjc.service.InspectionPriceService;

@RestController
@RequestMapping("/inspection")
public class InspectionController {

    @Autowired
    private InspectionCategoryService inspectionCategoryService;

    @Autowired
    private InspectionPriceService inspectionPriceService;

    /*
    检验分类管理
     */

    @PreAuthorize("hasRole('ROLE_NURSE')")
    @GetMapping("/category/list")
    public Result<PageResult<InspectionCategory>> categoryList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return inspectionCategoryService.listPage(pageNum, pageSize);
    }

    // 根据ID查询
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @GetMapping("/category/{id}")
    public Result<InspectionCategory> getCategoryById(@PathVariable Long id) {
        return inspectionCategoryService.getById(id);
    }

    // 添加
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @PostMapping("/category/add")
    public Result addCategory(@RequestBody InspectionCategory inspectionCategory) {
        return inspectionCategoryService.add(inspectionCategory);
    }

    // 修改
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @PutMapping("/category/update")
    public Result updateCategory(@RequestBody InspectionCategory inspectionCategory) {
        return inspectionCategoryService.update(inspectionCategory);
    }

    // 删除
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @DeleteMapping("/category/delete/{id}")
    public Result deleteCategory(@PathVariable Long id) {
        return inspectionCategoryService.deleteById(id);
    }

    /*
    检验项目价格管理
     */

    @PreAuthorize("hasRole('ROLE_NURSE')")
    @GetMapping("/price/list")
    public Result<PageResult<InspectionPrice>> priceList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return inspectionPriceService.listPage(pageNum, pageSize);
    }

    // 根据ID查询
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @GetMapping("/price/{id}")
    public Result<InspectionPrice> getPriceById(@PathVariable Long id) {
        return inspectionPriceService.getById(id);
    }

    // 根据分类编码查询
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @GetMapping("/price/category/{categoryCode}")
    public Result<PageResult<InspectionPrice>> listByCategory(
            @PathVariable String categoryCode,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return inspectionPriceService.listPageByCategoryCode(categoryCode, pageNum, pageSize);
    }

    // 添加
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @PostMapping("/price/add")
    public Result addPrice(@RequestBody InspectionPrice inspectionPrice) {
        return inspectionPriceService.add(inspectionPrice);
    }

    // 修改
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @PutMapping("/price/update")
    public Result updatePrice(@RequestBody InspectionPrice inspectionPrice) {
        return inspectionPriceService.update(inspectionPrice);
    }

    // 删除
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @DeleteMapping("/price/delete/{id}")
    public Result deletePrice(@PathVariable Long id) {
        return inspectionPriceService.deleteById(id);
    }
}
