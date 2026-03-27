package zjc.vo;

import lombok.Data;

import java.time.LocalDate;
@Data
public class DoctorScheduleVo {
    /**
     * 排班ID
     */
    private Long id;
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
