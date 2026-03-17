package zjc.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import zjc.Vo.PageResult;
import zjc.entity.Medicine;
import zjc.mapper.MedicineMapper;
import zjc.result.Result;
import zjc.service.MedicineService;

import java.time.LocalDateTime;

@Service
public class MedicineServiceImpl extends ServiceImpl<MedicineMapper, Medicine> implements MedicineService {
    @Override
    public Result<Long> create(Medicine medicine) {
        medicine.setCreateTime(LocalDateTime.now());
        medicine.setUpdateTime(LocalDateTime.now());
        this.save(medicine);
        return Result.success(medicine.getId());
    }

    @Override
    public Result<Void> update(Medicine medicine) {
        medicine.setUpdateTime(LocalDateTime.now());
        this.updateById(medicine);
        return Result.success();
    }

    @Override
    public Result<Void> delete(Long id) {
        this.removeById(id);
        return Result.success();
    }

    @Override
    public Result<Medicine> getById(Long id) {
        Medicine medicine = this.baseMapper.selectById(id);
        if (medicine == null) {
            return Result.fail("药品不存在");
        }
        return Result.success(medicine);
    }

    @Override
    public Result<PageResult<Medicine>> listAll(Integer pageNum, Integer pageSize, String medicineName, Long categoryId) {
        try {
            Page<Medicine> page = new Page<>(pageNum, pageSize);
            LambdaQueryWrapper<Medicine> queryWrapper = new LambdaQueryWrapper<>();
            if (StringUtils.hasText(medicineName)) {
                queryWrapper.like(Medicine::getMedicineName, medicineName);
            }
            if (categoryId != null) {
                queryWrapper.eq(Medicine::getCategoryId, categoryId);
            }
            queryWrapper.orderByDesc(Medicine::getCreateTime);
            
            Page<Medicine> result = this.page(page, queryWrapper);
            PageResult<Medicine> pageResult = new PageResult<>(
                    result.getTotal(),
                    (int) result.getPages(),
                    result.getRecords()
            );
            return Result.success(pageResult);
        } catch (Exception e) {
            log.error("药品查询失败: " + e.getMessage());
            return Result.fail("药品查询失败：" + e.getMessage());
        }
    }
}
