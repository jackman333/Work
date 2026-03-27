package zjc.vo;

import lombok.Data;

import java.time.LocalDate;

/**
 * 医生排班信息VO
 */
@Data
public class DoctorScheduleVo {
    /**
     * 排班ID
     */
    private Long scheduleId;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 医生照片
     */
    private String doctorImage;

    /**
     * 排班日期
     */
    private LocalDate scheduleDate;

    /**
     * 时段
     */
    private String timeSlot;

    /**
     * 最大预约数
     */
    private Integer maxAppointments;

    /**
     * 已预约数
     */
    private Integer bookedCount;

    /**
     * 状态
     */
    private String status;
}
