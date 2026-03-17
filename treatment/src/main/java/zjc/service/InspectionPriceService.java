package zjc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import zjc.Vo.PageResult;
import zjc.entity.InspectionPrice;
import zjc.result.Result;

public interface InspectionPriceService extends IService<InspectionPrice> {

    Result<PageResult<InspectionPrice>> listPage(Integer pageNum, Integer pageSize);

    Result<InspectionPrice> getById(Long id);

    Result add(InspectionPrice inspectionPrice);

    Result update(InspectionPrice inspectionPrice);

    Result deleteById(Long id);

    Result<PageResult<InspectionPrice>> listPageByCategoryCode(String categoryCode, Integer pageNum, Integer pageSize);
}
