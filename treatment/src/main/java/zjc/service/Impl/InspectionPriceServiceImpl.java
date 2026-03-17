package zjc.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import zjc.Vo.PageResult;
import zjc.entity.InspectionPrice;
import zjc.mapper.InspectionPriceMapper;
import zjc.result.Result;
import zjc.service.InspectionPriceService;

@Service
public class InspectionPriceServiceImpl extends ServiceImpl<InspectionPriceMapper, InspectionPrice>
        implements InspectionPriceService {

    @Autowired
    private InspectionPriceMapper inspectionPriceMapper;

    @Override
    public Result<PageResult<InspectionPrice>> listPage(Integer pageNum, Integer pageSize) {
        Page<InspectionPrice> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<InspectionPrice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InspectionPrice::getStatus, 1);
        Page<InspectionPrice> result = inspectionPriceMapper.selectPage(page, wrapper);
        PageResult<InspectionPrice> pageResult = new PageResult<>(
                result.getTotal(),
                (int) result.getPages(),
                result.getRecords()
        );
        return Result.success(pageResult);
    }

    @Override
    public Result<InspectionPrice> getById(Long id) {
        LambdaQueryWrapper<InspectionPrice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InspectionPrice::getId, id)
               .eq(InspectionPrice::getStatus, 1);
        InspectionPrice price = inspectionPriceMapper.selectOne(wrapper);
        if (price == null) {
            return Result.fail("检验项目不存在或已禁用");
        }
        return Result.success(price);
    }

    @Override
    public Result add(InspectionPrice inspectionPrice) {
        inspectionPrice.setStatus(1);
        int rows = inspectionPriceMapper.insert(inspectionPrice);
        if (rows > 0) {
            return Result.success();
        }
        return Result.fail("新增检验项目失败");
    }

    @Override
    public Result update(InspectionPrice inspectionPrice) {
        int rows = inspectionPriceMapper.updateById(inspectionPrice);
        if (rows > 0) {
            return Result.success();
        }
        return Result.fail("更新检验项目失败");
    }

    @Override
    public Result deleteById(Long id) {
        InspectionPrice price = new InspectionPrice();
        price.setId(id);
        price.setStatus(0);
        int rows = inspectionPriceMapper.updateById(price);
        if (rows > 0) {
            return Result.success();
        }
        return Result.fail("删除检验项目失败");
    }

    @Override
    public Result<PageResult<InspectionPrice>> listPageByCategoryCode(String categoryCode, Integer pageNum, Integer pageSize) {
        Page<InspectionPrice> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<InspectionPrice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InspectionPrice::getCategoryCode, categoryCode)
               .eq(InspectionPrice::getStatus, 1);
        Page<InspectionPrice> result = inspectionPriceMapper.selectPage(page, wrapper);
        PageResult<InspectionPrice> pageResult = new PageResult<>(
                result.getTotal(),
                (int) result.getPages(),
                result.getRecords()
        );
        return Result.success(pageResult);
    }
}
