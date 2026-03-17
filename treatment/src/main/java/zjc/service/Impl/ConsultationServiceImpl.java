package zjc.service.Impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import zjc.Vo.PageResult;
import zjc.dto.ConsultationDto;
import zjc.entity.Appointment;
import zjc.entity.Consultation;
import zjc.mapper.ConsultationMapper;
import zjc.mapper.DoctorScheduleMapper;
import zjc.result.Result;
import zjc.service.ConsultationService;
import org.springframework.stereotype.Service;
import zjc.utils.OrderNoGenerator;
import zjc.utils.SecurityContextUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class ConsultationServiceImpl extends ServiceImpl<ConsultationMapper, Consultation>
    implements ConsultationService{
    @Autowired
    private ConsultationMapper consultationMapper;
    @Autowired
    private DoctorScheduleMapper doctorScheduleMapper;

    @Transactional
    @Override
    public Result add(ConsultationDto consultationDto) {
        Consultation consultation = new Consultation();
        BeanUtils.copyProperties(consultationDto, consultation);
        Long userId = SecurityContextUtil.getCurrentUserId();
        consultation.setNurseId(userId);
        consultation.setStatus("IN_TREATMENT");

        try {
            String consultationNo = OrderNoGenerator.generate("CSL");
            consultation.setConsultationNo(consultationNo);
            Appointment appointment = consultationMapper.getByAppointmentNo(consultationDto.getAppointmentNo());
            consultation.setAppointmentId((appointment.getId()));
            consultation.setPetId(appointment.getPetId());
            consultation.setOwnerId(appointment.getOwnerId());
            consultation.setDoctorId(appointment.getDoctorId());
            consultation.setVisitDate(LocalDate.now());
            consultation.setSymptomDesc(appointment.getSymptomDesc());
            consultation.setCreateTime(LocalDateTime.now());
            consultationMapper.insert(consultation);

            consultationMapper.updateapstatus(consultation.getAppointmentId());

        }catch (Exception e)
        {
            throw  new RuntimeException("创建就诊记录失败");
        }
        return Result.success();
    }

    @Transactional
    @Override
    public Result addnoap(ConsultationDto consultationDto) {
        Consultation consultation = new Consultation();
        BeanUtils.copyProperties(consultationDto, consultation);
        Long userId = SecurityContextUtil.getCurrentUserId();
        consultation.setNurseId(userId);
        consultation.setStatus("IN_TREATMENT");

        try {
            String consultationNo = OrderNoGenerator.generate("CSL");
            consultation.setConsultationNo(consultationNo);

            String status = doctorScheduleMapper.selectStatusForUpdate(
                    consultationDto.getDoctorId(), consultationDto.getScheduleId());
            if (!"AVAILABLE".equals(status)) {
                throw new RuntimeException("医生状态异常或可接诊数已满");
            }

            consultation.setVisitDate(LocalDate.now());
            consultation.setCreateTime(LocalDateTime.now());
            consultationMapper.insert(consultation);

            int updateResult = doctorScheduleMapper.updateBookedCount(consultationDto.getScheduleId());
            if (updateResult != 1) {
                throw new RuntimeException("号源已被约满，创建就诊记录失败");
            }

        } catch (Exception e) {
            throw new RuntimeException("创建就诊记录失败: " + e.getMessage());
        }
        return Result.success();
    }

    @Override
    public Result treat(Consultation  consultation) {
        try {
            consultationMapper.Treat(consultation);
        }
        catch (Exception e)
        {
            log.error("就诊失败: "+e.getMessage());
            return Result.fail("就诊失败");
        }
        return Result.success();
    }

    @Override
    public void UpdateStatus(Long consultationId) {
        Consultation consultation=new Consultation();
        consultation.setId(consultationId);
        consultation.setStatus("COMPLETED");
        consultation.setEndTime(LocalDateTime.now());
        consultationMapper.UpdateStatus(consultation);
    }

    @Override
    public Result selectfinishtoday() {
        try {
            Page<Consultation> page = new Page<>(1, 10);
            Page<Consultation> result = consultationMapper.selectfinishtoday(page, LocalDateTime.now());
            PageResult<Consultation> pageResult = new PageResult<>(
                    result.getTotal(),
                    (int) result.getPages(),
                    result.getRecords());
            return Result.success(pageResult);
        }catch (Exception e)
        {
            log.error("就诊记录查询失败: "+e.getMessage());
            return Result.fail("就诊记录查询失败");
        }
    }
}




