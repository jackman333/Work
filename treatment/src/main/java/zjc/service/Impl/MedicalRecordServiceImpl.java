package zjc.service.Impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zjc.Vo.PageResult;
import zjc.dto.MedicalRecordDTO;
import zjc.entity.Consultation;
import zjc.entity.MedicalRecord;
import zjc.exception.BusinessException;
import zjc.mapper.ConsultationMapper;
import zjc.mapper.MedicalRecordMapper;
import zjc.result.Result;
import zjc.service.MedicalRecordService;
import zjc.utils.SecurityContextUtil;
import zjc.vo.MedicalRecordListVo;

import java.time.LocalDateTime;

@Service
public class MedicalRecordServiceImpl extends ServiceImpl<MedicalRecordMapper, MedicalRecord>
    implements MedicalRecordService{

    @Autowired
    private MedicalRecordMapper medicalRecordMapper;
    @Autowired
    private ConsultationMapper consultationMapper;

    @Override
    @Transactional
    public Result uploarecord(MedicalRecordDTO dto) {
        Consultation consultation = consultationMapper.selectByConsultationNo(dto.getConsultationNo());
        if (consultation == null) {
            throw new BusinessException(400, "就诊记录不存在: " + dto.getConsultationNo());
        }

        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setConsultationId(consultation.getId());
        medicalRecord.setPetId(consultation.getPetId());
        medicalRecord.setDoctorId(SecurityContextUtil.getCurrentUserId());
        medicalRecord.setChiefComplaint(consultation.getSymptomDesc());
        medicalRecord.setPresentIllnessHistory(dto.getPresentIllnessHistory());
        medicalRecord.setPastHistory(dto.getPastHistory());
        medicalRecord.setExaminationFindings(dto.getExaminationFindings());
        medicalRecord.setDiagnosis(dto.getDiagnosis());
        medicalRecord.setTreatmentPlan(dto.getTreatmentPlan());
        medicalRecord.setPrognosis(dto.getPrognosis());
        medicalRecord.setIsContagious(dto.getIsContagious());
        medicalRecord.setCreateTime(LocalDateTime.now());

        medicalRecordMapper.insert(medicalRecord);
        return Result.success("上传电子病历成功");
    }

    /**
     * 宠物主人查询病例档案
     */
    @Override
    public PageResult<MedicalRecordListVo> getOwnerMedicalRecords(Integer pageNum, Integer pageSize, String petName) {
        Long ownerId = SecurityContextUtil.getCurrentUserId();
        Page<MedicalRecordListVo> page = new Page<>(pageNum, pageSize);
        Page<MedicalRecordListVo> result = medicalRecordMapper.selectByOwnerId(page, ownerId, petName);
        return new PageResult<>(
                result.getTotal(),
                (int) result.getPages(),
                result.getRecords());
    }
}




