package zjc.service;

import zjc.dto.CreateTestSheetDto;
import zjc.entity.InspectionTestSheet;
import com.baomidou.mybatisplus.extension.service.IService;
import zjc.result.Result;
import zjc.vo.CategoryOptionVo;
import zjc.vo.CreateTestSheetVo;
import zjc.vo.PriceItemOptionVo;

import java.util.List;

/**
* @author jack'man
* @description 针对表【inspection_test_sheet(检查检验单表)】的数据库操作Service
* @createDate 2026-02-15 15:28:50
*/
public interface InspectionTestSheetService extends IService<InspectionTestSheet> {

    CreateTestSheetVo createInspectionSheet(CreateTestSheetDto createTestSheetDto);

    List<CategoryOptionVo> getCategoryOptions();

    List<PriceItemOptionVo> getItemOptions(String category);

    CreateTestSheetVo getSheetDetail(Long id);
}
