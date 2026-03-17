package zjc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import zjc.Vo.PageResult;
import zjc.entity.MedicineCategory;
import zjc.result.Result;

public interface MedicineCategoryService extends IService<MedicineCategory> {
    Result<Long> create(MedicineCategory medicineCategory);
    Result<Void> update(MedicineCategory medicineCategory);
    Result<Void> delete(Long id);
    Result<MedicineCategory> getById(Long id);
    Result<PageResult<MedicineCategory>> listAll(Integer pageNum, Integer pageSize);
}
