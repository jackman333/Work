package zjc.service;

import zjc.dto.CreateTestSheetDto;
import zjc.entity.InspectionTestSheet;
import com.baomidou.mybatisplus.extension.service.IService;
import zjc.vo.CategoryOptionVo;
import zjc.vo.CreateTestSheetVo;
import zjc.vo.PriceItemOptionVo;

import java.util.List;

public interface InspectionTestSheetService extends IService<InspectionTestSheet> {

    CreateTestSheetVo createInspectionSheet(CreateTestSheetDto createTestSheetDto);

    List<CategoryOptionVo> getCategoryOptions();

    List<PriceItemOptionVo> getItemOptions(String category);

    CreateTestSheetVo getSheetDetail(String consultationNo);
}
