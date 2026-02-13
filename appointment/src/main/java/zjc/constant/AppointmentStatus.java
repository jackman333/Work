package zjc.constant;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 预约状态
@Getter
@AllArgsConstructor
public enum AppointmentStatus {
    PENDING("待确认", "用户已提交，等待医生确认"),
    CONFIRMED("已确认", "医生确认接诊"),
    COMPLETED("已完成", "诊疗结束"),
    CANCELLED("已取消", "用户或医生取消"),
    EXPIRED("已过期", "预约时间已过未就诊");

    private final String desc;
    private final String detail;
}
