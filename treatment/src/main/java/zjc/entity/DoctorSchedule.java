package zjc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 医生排班表
 * @TableName doctor_schedule
 */
@TableName(value ="doctor_schedule")
@Data
public class DoctorSchedule {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long doctorId;

    private LocalDate scheduleDate;

    private Object timeSlot;

    private Integer maxAppointments;

    private Integer bookedCount;

    private Object status;

    private LocalDateTime createTime;
}
