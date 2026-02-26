package zjc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约记录响应表
 * @TableName appointment
 */
@TableName(value ="appointment")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class AppointmentVo {
    /**
     * 预约单号（如：APT20240101001）
     */
    private String appointmentNo;
    /**
     * 宠物
     */
    private String petName;

    /**
     * 预约医生
     */
    private String realName;

    /**
     * 预约日期
     */
    private LocalDate appointmentDate;

    /**
     * 时段
     */
    private String timeSlot;

    /**
     * 状态
     */
    private String status;
}