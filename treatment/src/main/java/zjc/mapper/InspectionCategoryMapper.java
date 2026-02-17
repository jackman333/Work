package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import zjc.entity.InspectionCategory;

import java.util.List;

@Mapper
public interface InspectionCategoryMapper extends BaseMapper<InspectionCategory> {
    @Select("select * from inspection_category where status = 1")
    List<InspectionCategory> selectActiveList();
}
