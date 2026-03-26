package zjc.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zjc.Vo.PageResult;
import zjc.constant.AppointmentEvent;
import zjc.constant.AppointmentStatus;
import zjc.dto.AppointmentDto;
import zjc.entity.Appointment;
import zjc.exception.BusinessException;
import zjc.mapper.AppointmentMapper;
import zjc.result.Result;
import zjc.service.AppointMentService;
import zjc.statemachine.AppointmentStateMachine;
import zjc.utils.OrderNoGenerator;
import zjc.utils.SecurityContextUtil;
import zjc.vo.AppointmentVo;
import zjc.vo.DoctorScheduleVo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Slf4j
@Service
public class AppointMentServiceImpl implements AppointMentService {
    @Autowired
    private AppointmentMapper AppointmentMapper;
    @Autowired
    private AppointmentLockImpl appointmentLock;
    @Autowired
    private TimedLocalLockImpl timedLocalLock;
    @Autowired
    private AppointmentStateMachine stateMachine;

    @Override
    public PageResult<DoctorScheduleVo> listPage(LocalDate date, Integer pageNum, Integer pageSize) {
        Page<DoctorScheduleVo> page = new Page<>(pageNum, pageSize);
        Page<DoctorScheduleVo> result = AppointmentMapper.selectPageList(page, date);
        return new PageResult<>(
                result.getTotal(),
                (int) result.getPages(),
                result.getRecords()
        );
    }
    //Redisson分布式锁
    @Override
    public Result AddRedissonLock(AppointmentDto appointmentDto) {
        return appointmentLock.AddRedissonLock(appointmentDto);
    }
    //本地锁
    @Override
    public Result AddLocalLock(AppointmentDto appointmentDto) {
        return timedLocalLock.addLocalLock(appointmentDto);
    }

    @Transactional
    @Override
    public String addAppointment(AppointmentDto  appointmentDto) {
        String appointmentNo = OrderNoGenerator.generate("APT");
        log.info("生成预约单号：{}", appointmentNo);
        Appointment appointment = new Appointment();
        BeanUtils.copyProperties(appointmentDto, appointment);
        appointment.setAppointmentNo(appointmentNo);
        appointment.setOwnerId(SecurityContextUtil.getCurrentUserId());
        appointment.setCreateTime(LocalDateTime.now());
        String status=AppointmentMapper.selectbydoctorid(appointment.getDoctorId(),appointment.getScheduleId());
        if (!"AVAILABLE".equals(status))
        {
            throw new BusinessException(400,"医生状态异常或预约已满");
        }
        appointment.setStatus(AppointmentStatus.PENDING);
        int insertResult=AppointmentMapper.addAppointment(appointment);
        if (insertResult != 1) {
            throw new RuntimeException("预约单插入失败");
        }
        int updateres=AppointmentMapper.updateSchedule(appointment.getScheduleId());
        if (updateres!=1)
        {
            throw new BusinessException(400,"号源已被约满，预约失败");
        }
        return appointmentNo;
    }

    @Override
    public Result GetMyAppointments(Integer pageNum, Integer pageSize) {
        Long userId=SecurityContextUtil.getCurrentUserId();
        String type=SecurityContextUtil.getCurrentUserType();
        Page<AppointmentVo> page = new Page<>(pageNum, pageSize);
        Page<AppointmentVo> result;
        try {
            if (!"STAFF".equals(type)) {
                result = AppointmentMapper.selectappointments(page, userId);
            } else {
                result = AppointmentMapper.selectdoctorappointments(page, userId);
            }
            PageResult<AppointmentVo> pageResult = new PageResult<>(
                    result.getTotal(),
                    (int) result.getPages(),
                    result.getRecords()
            );
            if (pageResult.getList().isEmpty())
            {
                throw new BusinessException(400,"没有预约记录");
            }
            return Result.success(pageResult);
        }catch (Exception e)
        {
            log.error("查询预约失败",e.getMessage());
            throw new RuntimeException("查询预约失败："+e.getMessage());
        }
    }

    @Transactional
    @Override
    public Result cancelAppointment(Long appointmentid) {
        try {
            Appointment appointment=AppointmentMapper.selectById(appointmentid);
            if (appointment==null)
            {
                throw new BusinessException(400,"预约不存在");
            }
            if (SecurityContextUtil.getCurrentUserType().equals("OWNER")) {
                if (!appointment.getOwnerId().equals(SecurityContextUtil.getCurrentUserId())) {
                    throw new BusinessException(403,"无权限取消预约");
                }
            }
            if (SecurityContextUtil.getCurrentUserType().equals("STAFF")){
                if (!appointment.getDoctorId().equals(SecurityContextUtil.getCurrentUserId()))
                {
                    throw new BusinessException(403,"无权限取消预约");
                }
            }
            stateMachine.transition(appointment, AppointmentEvent.USER_CANCEL);
            AppointmentMapper.cancelAppointment(appointment);
            return Result.success("取消预约成功");
        }
        catch (BusinessException e) {
            return Result.fail(e.getMessage());
        }
        catch (Exception e)
        {
            log.error("取消预约失败", e);
            return Result.fail("取消预约失败");
        }
    }

    @Transactional
    @Override
    public Result confineAppointment(String appointmentNo) {
        try {
            Appointment appointment = AppointmentMapper.selectByAppointmentNo(appointmentNo);
            if (appointment == null) {
                throw new BusinessException(400, "预约不存在");
            }
            stateMachine.transition(appointment, AppointmentEvent.DOCTOR_CONFIRM);
            AppointmentMapper.confineAppointment(appointmentNo);
            return Result.success("确认预约成功");
        } catch (BusinessException e) {
            return Result.fail("确认预约失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("确认预约失败", e);
            return Result.fail("确认预约失败");
        }
    }
//
//    @Scheduled(cron = "0 0 0,12,18 * * ?")
//    @Transactional
//    public void expireTask() {
//        LocalDate today = LocalDate.now();
//        int nowOrder = getCurrentOrder();
//        List<Appointment> list = AppointmentMapper.findExpiredAppointments(today, nowOrder);
//        for (Appointment apt : list) {
//            AppointmentMapper.updateStatus(apt.getAppointmentNo(),AppointmentStatus.EXPIRED);
//            AppointmentMapper.cancelbooked_count(apt.getScheduleId());
//            log.info("预约[{}]已过期", apt.getAppointmentNo());
//        }
//    }
//
//    private int getCurrentOrder() {
//        LocalTime t = LocalTime.now();
//        if (t.isBefore(LocalTime.NOON)) return 2;
//        if (t.isBefore(LocalTime.of(18,0))) return 3;
//        return 4;
//    }

    @Override
    public Result selecttodayappintment() {
        try {
            Page<AppointmentVo> page = new Page<>(1, 10);
            Page<AppointmentVo> result;
            if (!SecurityContextUtil.getCurrentUsername().equals("admin")) {
                result = AppointmentMapper.selectdoctortodayappointments(page, SecurityContextUtil.getCurrentUserId(), LocalDate.now());
            } else {
                result = AppointmentMapper.selecttodayappintment(page, LocalDate.now());
            }
            PageResult<AppointmentVo> pageResult = new PageResult<>(
                    result.getTotal(),
                    (int) result.getPages(),
                    result.getRecords()
            );
            return Result.success(pageResult);
        }
        catch (Exception e)
        {
            return Result.fail("查询今日预约失败");
        }
    }

    @Override
    public Result selectwaitappintment() {
        Long num;
        try {
            if (!"admin".equals(SecurityContextUtil.getCurrentUsername())){
                num = AppointmentMapper.selectdoctorwaitappintment(SecurityContextUtil.getCurrentUserId(),LocalDate.now());
            }else {
                num=AppointmentMapper.selectwaitappintment(LocalDate.now());
            }
            Long count=num;
            return Result.success(count);
        } catch (Exception e)
        {
            log.error("查询待今日待诊数失败: {}", e.getMessage());
            return Result.fail("查询待今日待诊数失败");
        }
    }

    @Override
    public Result selectconfineappintment() {
        try {
            Page<AppointmentVo> page = new Page<>(1, 10);
            Page<AppointmentVo> result = AppointmentMapper.selectconfineappintment(page, LocalDate.now());
            PageResult<AppointmentVo> pageResult = new PageResult<>(
                    result.getTotal(),
                    (int) result.getPages(),
                    result.getRecords()
            );
            return Result.success(pageResult);
        } catch (Exception e)
        {
            log.error("查询今日未登记数失败: {}", e.getMessage());
            return Result.fail("查询今日未登记数失败");
        }
    }
}
