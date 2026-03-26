package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import zjc.entity.InspectionTestSheet;

import java.math.BigDecimal;

@Mapper
public interface InspectionTestSheetMapper extends BaseMapper<InspectionTestSheet> {
    @Select("select total_amount from inspection_test_sheet where consultation_id=#{consultationId}")
    BigDecimal selectbycid(Long consultationId);

    @Select("SELECT * FROM inspection_test_sheet WHERE consultation_id = #{consultationId}")
    InspectionTestSheet selectByConsultationId(Long consultationId);
}
