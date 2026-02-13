package zjc.vo;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import zjc.constant.AppointmentStatus;

import java.time.LocalDate;

/**
 * 预约信息
 * @TableName appointment
 */
@TableName(value ="appointment")
@Data
public class AppointmentVo {
    /**
     * 预约单号
     */
    private String appointmentNo;
    /**
     * 宠物名字
     */
    private String petName;
    /**
     * 医生姓名
     */
    private Long doctorName;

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
    private AppointmentStatus status;

    /**
     * 取消原因
     */
    private String cancelReason;
}