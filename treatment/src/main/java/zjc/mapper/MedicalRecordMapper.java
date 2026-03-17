package zjc.mapper;

import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Service;
import zjc.entity.Consultation;
import zjc.entity.MedicalRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @author jack'man
* @description 针对表【medical_record(电子病历表)】的数据库操作Mapper
* @createDate 2026-02-15 15:54:37
* @Entity zjc.entity.MedicalRecord
*/
public interface MedicalRecordMapper extends BaseMapper<MedicalRecord> {

    @Select("select * from consultation where id=#{consultationId}")
    Consultation getConsultationById(Long consultationId);
}




