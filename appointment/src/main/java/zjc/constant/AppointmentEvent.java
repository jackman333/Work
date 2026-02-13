package zjc.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AppointmentEvent {
    USER_BOOK,      // 用户提交预约
    DOCTOR_CONFIRM, // 医生确认
    COMPLETE,       // 诊疗完成
    DOCTOR_REJECT,  // 医生拒诊（可扩展）
    USER_CANCEL,    // 用户取消
    EXPIRE          // 定时任务触发过期
}
