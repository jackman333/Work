package zjc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import zjc.Vo.PageResult;
import zjc.entity.Medicine;
import zjc.result.Result;

public interface MedicineService extends IService<Medicine> {
    Result<Long> create(Medicine medicine);
    Result<Void> update(Medicine medicine);
    Result<Void> delete(Long id);
    Result<Medicine> getById(Long id);
    Result<PageResult<Medicine>> listAll(Integer pageNum, Integer pageSize, String medicineName, Long categoryId);
}
