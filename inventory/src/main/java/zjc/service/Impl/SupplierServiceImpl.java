package zjc.service.Impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import zjc.Vo.PageResult;
import zjc.entity.Supplier;
import zjc.mapper.SupplierMapper;
import zjc.result.Result;
import zjc.service.SupplierService;

import java.time.LocalDateTime;

@Service
public class SupplierServiceImpl extends ServiceImpl<SupplierMapper, Supplier> implements SupplierService {
    @Override
    public Result<Long> create(Supplier supplier) {
        supplier.setCreateTime(LocalDateTime.now());
        this.save(supplier);
        return Result.success(supplier.getId());
    }

    @Override
    public Result<Void> updateSupplier(Supplier supplier) {
        this.updateById(supplier);
        return Result.success();
    }

    @Override
    public Result<Void> deleteSupplier(Long id) {
        this.removeById(id);
        return Result.success();
    }

    @Override
    public Result<Supplier> getById(Long id) {
        Supplier s = this.baseMapper.selectById(id);
        if (s == null) return Result.fail("供应商不存在");
        return Result.success(s);
    }

    @Override
    public Result<PageResult<Supplier>> listAll(Integer pageNum, Integer pageSize) {
        try {
            Page<Supplier> page = new Page<>(pageNum, pageSize);
            Page<Supplier> result = this.page(page);
            PageResult<Supplier> pageResult = new PageResult<>(
                    result.getTotal(),
                    (int) result.getPages(),
                    result.getRecords()
            );
            return Result.success(pageResult);
        } catch (Exception e) {
            log.error("供应商查询失败: " + e.getMessage());
            return Result.fail("供应商查询失败：" + e.getMessage());
        }
    }
}
