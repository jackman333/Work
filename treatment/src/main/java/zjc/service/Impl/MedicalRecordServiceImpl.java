package zjc.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import zjc.entity.Consultation;
import zjc.entity.MedicalRecord;
import zjc.result.Result;
import zjc.service.MedicalRecordService;
import zjc.mapper.MedicalRecordMapper;
import org.springframework.stereotype.Service;
import zjc.utils.SecurityContextUtil;

/**
* @author jack'man
* @description 针对表【medical_record(电子病历表)】的数据库操作Service实现
* @createDate 2026-02-15 15:54:37
*/
@Service
public class MedicalRecordServiceImpl extends ServiceImpl<MedicalRecordMapper, MedicalRecord>
    implements MedicalRecordService{

    @Autowired
    private MedicalRecordMapper medicalRecordMapper;
    /*
    上传电子病历
     */
    @Override
    public Result uploarecord(MedicalRecord medicalRecord) {
        try {
            //查询就诊记录信息
            Long consultationId = medicalRecord.getConsultationId();
            Consultation consultation = medicalRecordMapper.getConsultationById(consultationId);
            medicalRecord.setPetId(consultation.getPetId());
            medicalRecord.setChiefComplaint(consultation.getSymptomDesc());
            //查询用户id
            Long doctorId = SecurityContextUtil.getCurrentUserId();
            medicalRecord.setDoctorId(doctorId);

            medicalRecordMapper.insert(medicalRecord);
        } catch (Exception e) {
            return Result.fail("上传电子病历失败");
        }
        return Result.success("上传电子病历成功");
    }
}




