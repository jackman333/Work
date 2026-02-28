package zjc.task;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import zjc.constant.AppointmentEvent;
import zjc.constant.AppointmentStatus;
import zjc.entity.Appointment;
import zjc.exception.BusinessException;
import zjc.mapper.AppointmentMapper;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
/*
定时任务清理过期预约
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CleanExpireAppointment {
    private final zjc.mapper.AppointmentMapper AppointmentMapper;
    private final zjc.statemachine.AppointmentStateMachine stateMachine;
    /*
    定时任务清理过期预约
     */
    @Scheduled(cron = "0 0 0,12,18 * * ?")
    @Transactional
    public void expireTask() {
        // 今天
        LocalDate today = LocalDate.now();
        // 当前时段
        int nowOrder = getCurrentOrder();

        List<Appointment> list = AppointmentMapper.findExpiredAppointments(today, nowOrder);

        for (Appointment apt : list) {
            try {
                stateMachine.transition(apt, AppointmentEvent.EXPIRE);
                AppointmentMapper.updateStatus(apt.getAppointmentNo(), AppointmentStatus.EXPIRED);
                log.info("预约[{}]已过期", apt.getAppointmentNo());
            } catch (BusinessException e) {
                log.warn("预约[{}]过期处理失败: {}", apt.getAppointmentNo(), e.getMessage());
            }
        }
    }

    /*
    获取当前时段
     */
    private int getCurrentOrder() {
        LocalTime t = LocalTime.now();
        if (t.isBefore(LocalTime.NOON)) return 2;      // 12点前，上午已结束
        if (t.isBefore(LocalTime.of(18,0))) return 3;  // 18点前，下午已结束
        return 4;  // 晚上已结束（实际上晚上结束就是第二天了）
    }
}
