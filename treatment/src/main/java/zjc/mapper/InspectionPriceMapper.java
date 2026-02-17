package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import zjc.entity.InspectionPrice;

import java.util.List;

@Mapper
public interface InspectionPriceMapper extends BaseMapper<InspectionPrice> {
    InspectionPrice selectByCode(@Param("itemCode") String itemCode);
    List<InspectionPrice> selectByCategory(@Param("categoryCode") String categoryCode);
    List<InspectionPrice> selectActiveList();
}
