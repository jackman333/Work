package zjc.service.Impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import zjc.Vo.PageResult;
import zjc.dto.ConsultationDto;
import zjc.entity.Appointment;
import zjc.entity.Consultation;
import zjc.entity.Pet;
import zjc.entity.PetOwner;
import zjc.exception.BusinessException;
import zjc.mapper.ConsultationMapper;
import zjc.mapper.DoctorScheduleMapper;
import zjc.Mapper.OwnerMapper;
import zjc.result.Result;
import zjc.service.BillService;
import zjc.service.ConsultationService;
import org.springframework.stereotype.Service;
import zjc.utils.OrderNoGenerator;
import zjc.utils.SecurityContextUtil;
import zjc.vo.ConsultationListVo;
import zjc.vo.DoctorConsultationVo;
import zjc.vo.DoctorScheduleVo;
import zjc.vo.OwnerWithPetsVo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
@Slf4j
@Service
public class ConsultationServiceImpl extends ServiceImpl<ConsultationMapper, Consultation>
    implements ConsultationService{
    @Autowired
    private ConsultationMapper consultationMapper;
    @Autowired
    private DoctorScheduleMapper doctorScheduleMapper;
    @Autowired
    private OwnerMapper ownerMapper;
    @Autowired
    private BillService billService;
    //有预约创建就诊记录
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
        return Result.success(consultation.getConsultationNo());
    }

    @Override
    public OwnerWithPetsVo getOwnerWithPetsByUsername(String username) {
        PetOwner owner = ownerMapper.selectByUsername(username);
        if (owner == null) {
            throw new BusinessException(400, "宠物主人不存在: " + username);
        }

        List<Pet> pets = ownerMapper.selectPetListByOwnerId(owner.getId());

        OwnerWithPetsVo result = new OwnerWithPetsVo();
        result.setOwnerId(owner.getId());
        result.setOwnerName(owner.getRealName());

        List<OwnerWithPetsVo.PetInfo> petInfos = pets.stream().map(pet -> {
            OwnerWithPetsVo.PetInfo info = new OwnerWithPetsVo.PetInfo();
            info.setPetId(pet.getId());
            info.setPetName(pet.getPetName());
            return info;
        }).collect(Collectors.toList());

        result.setPets(petInfos);
        return result;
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
                throw new BusinessException(400,"医生状态异常或可接诊数已满");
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
    //医生初步诊断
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

        Long scheduleId = consultationMapper.selectScheduleIdByConsultationId(consultationId);
        if (scheduleId != null) {
            int result = doctorScheduleMapper.decreaseBookedCount(scheduleId);
            if (result != 1) {
                log.warn("诊疗完成扣减排班已预约数失败，consultationId={}, scheduleId={}", consultationId, scheduleId);
            }
        }

        //自动创建收费单
        try {
            Consultation consultationEntity = consultationMapper.selectById(consultationId);
            if (consultationEntity == null) {
                log.error("就诊记录不存在，consultationId={}", consultationId);
                return;
            }

            String consultationNo = consultationEntity.getConsultationNo();
            Result<String> billResult = billService.createBillFromPrescription(consultationNo);

            if (billResult.getCode() == 200) {
                log.info("诊疗结束自动创建收费单成功，consultationNo={}, billNo={}",
                    consultationNo, billResult.getData());
            } else {
                log.error("诊疗结束自动创建收费单失败: consultationNo={}, error={}",
                    consultationNo, billResult.getMsg());
            }
        } catch (Exception e) {
            log.error("诊疗结束自动创建收费单异常", e);
        }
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
    //宠物主人查询
    @Override
    public PageResult<ConsultationListVo> getOwnerConsultationList(Integer pageNum, Integer pageSize) {
        Long ownerId = SecurityContextUtil.getCurrentUserId();
        Page<ConsultationListVo> page = new Page<>(pageNum, pageSize);
        Page<ConsultationListVo> result = consultationMapper.selectByOwnerId(page, ownerId);
        return new PageResult<>(
                result.getTotal(),
                (int) result.getPages(),
                result.getRecords());
    }

    /**
     * 查询当日医生排班信息
     */
    @Override
    public PageResult<DoctorScheduleVo> getTodayDoctorSchedule(LocalDate date, Integer pageNum, Integer pageSize) {
        Page<DoctorScheduleVo> page = new Page<>(pageNum, pageSize);
        Page<DoctorScheduleVo> result = consultationMapper.selectTodayDoctorSchedule(page, date);
        return new PageResult<>(
                result.getTotal(),
                (int) result.getPages(),
                result.getRecords()
        );
    }

    /**
     * 医生查询今日接诊单列表
     */
    @Override
    public PageResult<DoctorConsultationVo> getDoctorTodayConsultations(Integer pageNum, Integer pageSize, String consultationNo) {
        Long doctorId = SecurityContextUtil.getCurrentUserId();
        Page<DoctorConsultationVo> page = new Page<>(pageNum, pageSize);
        Page<DoctorConsultationVo> result = consultationMapper.selectDoctorTodayConsultations(page, doctorId, consultationNo);
        return new PageResult<>(
                result.getTotal(),
                (int) result.getPages(),
                result.getRecords());
    }
}




