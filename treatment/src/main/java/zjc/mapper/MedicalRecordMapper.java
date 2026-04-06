package zjc.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import zjc.entity.Consultation;
import zjc.entity.MedicalRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import zjc.vo.MedicalRecordListVo;

/**
* @author jack'man
* @description 针对表【medical_record(电子病历表)】的数据库操作Mapper
* @createDate 2026-02-15 15:54:37
* @Entity zjc.entity.MedicalRecord
*/
public interface MedicalRecordMapper extends BaseMapper<MedicalRecord> {

    @Select("select * from consultation where id=#{consultationId}")
    Consultation getConsultationById(Long consultationId);

    Page<MedicalRecordListVo> selectByOwnerId(Page<MedicalRecordListVo> page, 
            @Param("ownerId") Long ownerId, 
            @Param("petName") String petName);
}




