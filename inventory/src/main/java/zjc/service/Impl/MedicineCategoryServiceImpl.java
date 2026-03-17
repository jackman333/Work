package zjc.service.Impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import zjc.Vo.PageResult;
import zjc.entity.MedicineCategory;
import zjc.mapper.MedicineCategoryMapper;
import zjc.result.Result;
import zjc.service.MedicineCategoryService;

import java.time.LocalDateTime;

@Service
public class MedicineCategoryServiceImpl extends ServiceImpl<MedicineCategoryMapper, MedicineCategory> implements MedicineCategoryService {
    @Override
    public Result<Long> create(MedicineCategory medicineCategory) {
        medicineCategory.setCreateTime(LocalDateTime.now());
        medicineCategory.setUpdateTime(LocalDateTime.now());
        this.save(medicineCategory);
        return Result.success(medicineCategory.getId());
    }

    @Override
    public Result<Void> update(MedicineCategory medicineCategory) {
        medicineCategory.setUpdateTime(LocalDateTime.now());
        this.updateById(medicineCategory);
        return Result.success();
    }

    @Override
    public Result<Void> delete(Long id) {
        this.removeById(id);
        return Result.success();
    }

    @Override
    public Result<MedicineCategory> getById(Long id) {
        MedicineCategory category = this.baseMapper.selectById(id);
        if (category == null) {
            return Result.fail("药品种类不存在");
        }
        return Result.success(category);
    }

    @Override
    public Result<PageResult<MedicineCategory>> listAll(Integer pageNum, Integer pageSize) {
        try {
            Page<MedicineCategory> page = new Page<>(pageNum, pageSize);
            Page<MedicineCategory> result = this.page(page);
            PageResult<MedicineCategory> pageResult = new PageResult<>(
                    result.getTotal(),
                    (int) result.getPages(),
                    result.getRecords()
            );
            return Result.success(pageResult);
        } catch (Exception e) {
            log.error("药品种类查询失败: " + e.getMessage());
            return Result.fail("药品种类查询失败：" + e.getMessage());
        }
    }
}
