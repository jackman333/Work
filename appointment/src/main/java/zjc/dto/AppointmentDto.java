package zjc.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约登记信息
 * @TableName appointment
 */
@TableName(value ="appointment")
@Data
public class AppointmentDto {
    /**
     * 宠物ID
     */
    private Long petId;

    /**
     * 预约医生ID
     */
    private Long doctorId;

    /**
     * 排班ID
     */
    private Long scheduleId;

    /**
     * 预约日期
     */
    private LocalDate appointmentDate;

    /**
     * 时段
     */
    private String timeSlot;

    /**
     * 症状描述（预约时填写）
     */
    private String symptomDesc;

    /**
     * 状态
     */
    private String status;

    /**
     * 取消原因
     */
    private String cancelReason;
}