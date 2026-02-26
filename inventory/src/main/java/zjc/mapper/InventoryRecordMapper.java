package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import zjc.entity.InventoryRecord;

import java.time.LocalDateTime;

@Mapper
public interface InventoryRecordMapper extends BaseMapper<InventoryRecord> {
    @Select("select count(*) from inventory_record where record_type='INBOUND' and create_time = #{date}")
    Long selectbydate(LocalDateTime date);
}
