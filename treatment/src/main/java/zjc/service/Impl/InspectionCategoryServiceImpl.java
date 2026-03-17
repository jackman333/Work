package zjc.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import zjc.Vo.PageResult;
import zjc.entity.InspectionCategory;
import zjc.mapper.InspectionCategoryMapper;
import zjc.result.Result;
import zjc.service.InspectionCategoryService;

@Service
public class InspectionCategoryServiceImpl extends ServiceImpl<InspectionCategoryMapper, InspectionCategory>
        implements InspectionCategoryService {

    @Autowired
    private InspectionCategoryMapper inspectionCategoryMapper;

    @Override
    public Result<PageResult<InspectionCategory>> listPage(Integer pageNum, Integer pageSize) {
        Page<InspectionCategory> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<InspectionCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InspectionCategory::getStatus, 1);
        wrapper.orderByAsc(InspectionCategory::getSortOrder);
        Page<InspectionCategory> result = inspectionCategoryMapper.selectPage(page, wrapper);
        PageResult<InspectionCategory> pageResult = new PageResult<>(
                result.getTotal(),
                (int) result.getPages(),
                result.getRecords()
        );
        return Result.success(pageResult);
    }

    @Override
    public Result<InspectionCategory> getById(Long id) {
        LambdaQueryWrapper<InspectionCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InspectionCategory::getId, id)
               .eq(InspectionCategory::getStatus, 1);
        InspectionCategory category = inspectionCategoryMapper.selectOne(wrapper);
        if (category == null) {
            return Result.fail("分类不存在或已禁用");
        }
        return Result.success(category);
    }

    @Override
    public Result add(InspectionCategory inspectionCategory) {
        inspectionCategory.setStatus(1);
        int rows = inspectionCategoryMapper.insert(inspectionCategory);
        if (rows > 0) {
            return Result.success();
        }
        return Result.fail("新增分类失败");
    }

    @Override
    public Result update(InspectionCategory inspectionCategory) {
        int rows = inspectionCategoryMapper.updateById(inspectionCategory);
        if (rows > 0) {
            return Result.success();
        }
        return Result.fail("更新分类失败");
    }

    @Override
    public Result deleteById(Long id) {
        InspectionCategory category = new InspectionCategory();
        category.setId(id);
        category.setStatus(0);
        int rows = inspectionCategoryMapper.updateById(category);
        if (rows > 0) {
            return Result.success();
        }
        return Result.fail("删除分类失败");
    }
}
