package zjc.statemachine;

import org.springframework.stereotype.Component;
import zjc.constant.AppointmentEvent;
import zjc.constant.AppointmentStatus;
import zjc.entity.Appointment;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static zjc.constant.AppointmentEvent.*;
import static zjc.constant.AppointmentStatus.*;


/*
todo 状态机配置
 */
@Component
public class AppointmentStateMachine {
    // 定义允许的状态流转：当前状态 → (事件 → 目标状态)
    private static final Map<AppointmentStatus, Map<AppointmentEvent, AppointmentStatus>> TRANSITIONS = new HashMap<>();

    static {
        // 初始化状态流转表（类似路由表）
        TRANSITIONS.put(PENDING, Map.of(
                DOCTOR_CONFIRM, CONFIRMED,  // 待确认 → 医生确认 → 已确认
                USER_CANCEL, CANCELLED,     // 待确认 → 用户取消 → 已取消
                EXPIRE, EXPIRED             // 待确认 → 过期 → 已过期
        ));

        TRANSITIONS.put(CONFIRMED, Map.of(
                COMPLETE, COMPLETED,        // 已确认 → 诊疗完成 → 已完成
                USER_CANCEL, CANCELLED      // 已确认 → 取消（可能需要扣费规则）
        ));

        // COMPLETED/CANCELLED/EXPIRED 是终态，不能再流转
    }

//    /**
//     * 执行状态转移（带校验）
//     */
//    public boolean transition(Appointment appointment, AppointmentEvent event) {
//        AppointmentStatus current = appointment.getStatus();
//
//        // 1. 查表看是否允许流转
//        Map<AppointmentEvent, AppointmentStatus> fromCurrent = TRANSITIONS.get(current);
//        if (fromCurrent == null || !fromCurrent.containsKey(event)) {
//            throw new IllegalStateException(
//                    String.format("状态[%s]不允许执行事件[%s]", current, event)
//            );
//        }
//
//        // 2. 获取目标状态
//        AppointmentStatus target = fromCurrent.get(event);
//
//        // 3. 执行转移前的业务校验
//        validateBeforeTransition(appointment, event, target);
//
//        // 4. 更新状态（实际项目中这里要更新数据库）
//        appointment.setStatus(target);
//        appointment.setUpdateTime(LocalDateTime.now());
//
//        // 5. 执行转移后的动作
//        afterTransition(appointment, event, target);
//
//        return true;
//    }
//
//    // 转移前校验（业务规则）
//    private void validateBeforeTransition(Appointment appointment, AppointmentEvent event, AppointmentStatus target) {
//        if (event == USER_CANCEL && appointment.getAppointmentDate().isBefore(LocalDate.now())) {
//            throw new BusinessException("预约当天不能取消");
//        }
//    }
//
//    // 转移后动作（副作用）
//    private void afterTransition(Appointment appointment, AppointmentEvent event, AppointmentStatus target) {
//        if (target == CANCELLED) {
//            // 释放号源
//            releaseScheduleSlot(appointment.getScheduleId());
//            // 发送通知
//            sendCancelNotification(appointment);
//        } else if (target == CONFIRMED) {
//            sendConfirmNotification(appointment);
//        }
//    }
}
