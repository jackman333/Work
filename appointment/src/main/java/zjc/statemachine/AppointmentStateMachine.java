package zjc.statemachine;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import zjc.constant.AppointmentEvent;
import zjc.constant.AppointmentStatus;
import zjc.entity.Appointment;
import zjc.exception.BusinessException;
import zjc.mapper.AppointmentMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static zjc.constant.AppointmentEvent.*;
import static zjc.constant.AppointmentStatus.*;


@Component
@Slf4j
public class AppointmentStateMachine {
    private static final Map<AppointmentStatus, Map<AppointmentEvent, AppointmentStatus>> TRANSITIONS = new HashMap<>();

    @Autowired
    private AppointmentMapper appointmentMapper;
    /*
     * 状态流转关系
     */
    static {
        TRANSITIONS.put(PENDING, Map.of(
                DOCTOR_CONFIRM, CONFIRMED,
                USER_CANCEL, CANCELLED,
                EXPIRE, EXPIRED
        ));

        TRANSITIONS.put(CONFIRMED, Map.of(
                COMPLETE, COMPLETED,
                USER_CANCEL, CANCELLED
        ));
    }
    /*
     * 状态流转
     */
    public boolean transition(Appointment appointment, AppointmentEvent event) {
        AppointmentStatus current = appointment.getStatus();

        Map<AppointmentEvent, AppointmentStatus> fromCurrent = TRANSITIONS.get(current);
        if (fromCurrent == null || !fromCurrent.containsKey(event)) {
            throw new BusinessException(400, 
                    String.format("状态[%s]不允许执行事件[%s]", current.getDesc(), event.name()));
        }

        AppointmentStatus target = fromCurrent.get(event);

        validateBeforeTransition(appointment, event, target);

        appointment.setStatus(target);
        appointment.setUpdateTime(LocalDateTime.now());

        afterTransition(appointment, event, target);

        log.info("预约[{}]状态流转: {} -> {}, 事件: {}", 
                appointment.getAppointmentNo(), current, target, event);
        return true;
    }
    /*
     * 状态流转前的校验
     */
    private void validateBeforeTransition(Appointment appointment, AppointmentEvent event, AppointmentStatus target) {
        if (event == USER_CANCEL && appointment.getAppointmentDate().isBefore(LocalDate.now())) {
            throw new BusinessException(400, "预约当天不能取消");
        }
        if (event == USER_CANCEL && target == CANCELLED) {
            if (appointment.getStatus() == CONFIRMED) {
                log.warn("预约[{}]在已确认状态下取消，可能需要扣费规则", appointment.getAppointmentNo());
            }
        }
    }
    /*
     * 状态流转后的处理
     */
    private void afterTransition(Appointment appointment, AppointmentEvent event, AppointmentStatus target) {
        if (target == CANCELLED) {
            releaseScheduleSlot(appointment.getScheduleId());
            log.info("预约[{}]已取消，释放排班号源[{}]", appointment.getAppointmentNo(), appointment.getScheduleId());
        } else if (target == CONFIRMED) {
            log.info("预约[{}]已确认，等待就诊", appointment.getAppointmentNo());
        } else if (target == COMPLETED) {
            log.info("预约[{}]诊疗完成", appointment.getAppointmentNo());
        } else if (target == EXPIRED) {
            releaseScheduleSlot(appointment.getScheduleId());
            log.info("预约[{}]已过期，释放排班号源[{}]", appointment.getAppointmentNo(), appointment.getScheduleId());
        }
    }
    /*
     * 释放排班号源
     */
    private void releaseScheduleSlot(Long scheduleId) {
        if (scheduleId != null) {
            appointmentMapper.cancelbooked_count(scheduleId);
        }
    }
    /*
     * 是否可以进行状态流转
     */
    public boolean canTransition(AppointmentStatus current, AppointmentEvent event) {
        Map<AppointmentEvent, AppointmentStatus> fromCurrent = TRANSITIONS.get(current);
        return fromCurrent != null && fromCurrent.containsKey(event);
    }
}
