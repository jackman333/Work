package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import zjc.entity.Prescription;

@Mapper
public interface PrescriptionMapper extends BaseMapper<Prescription> {

    @Select("SELECT * FROM prescription WHERE consultation_id = #{consultationId} ORDER BY create_time DESC LIMIT 1")
    Prescription selectByConsultationId(Long consultationId);
}
