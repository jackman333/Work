package zjc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import zjc.Vo.PageResult;
import zjc.entity.Supplier;
import zjc.result.Result;

import java.util.List;

public interface SupplierService extends IService<Supplier> {
    Result<Long> create(Supplier supplier);
    Result<Void> updateSupplier(Supplier supplier);
    Result<Void> deleteSupplier(Long id);
    Result<Supplier> getById(Long id);
    Result<PageResult<Supplier>> listAll(Integer pageNum, Integer pageSize );
}
