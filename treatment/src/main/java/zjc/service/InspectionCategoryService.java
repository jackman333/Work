package zjc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import zjc.Vo.PageResult;
import zjc.entity.InspectionCategory;
import zjc.result.Result;

public interface InspectionCategoryService extends IService<InspectionCategory> {

    Result<PageResult<InspectionCategory>> listPage(Integer pageNum, Integer pageSize);

    Result<InspectionCategory> getById(Long id);

    Result add(InspectionCategory inspectionCategory);

    Result update(InspectionCategory inspectionCategory);

    Result deleteById(Long id);
}
