package zjc.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
/*
护士创建就诊记录
 */
@TableName(value ="consultation")
@Data
public class ConsultationDto {
    /**
     * 预约号（现场挂号可为空）
     */
    private String appointmentNo;

    /**
     * 宠物ID（无预约时必填）
     */
    private Long petId;

    /**
     * 主人ID（无预约时必填）
     */
    private Long ownerId;

    /**
     * 医生ID（无预约时必填）
     */
    private Long doctorId;

    /**
     * 排班ID（无预约时必填）
     */
    private Long scheduleId;

    /**
     * 症状描述（无预约时必填）
     */
    private String symptomDesc;

    /**
     * 当日体重(kg)
     */
    private BigDecimal weight;

    /**
     * 体温(℃)
     */
    private BigDecimal temperature;

    /**
     * 心率(次/分)
     */
    private Integer heartRate;

    /**
     * 是否急诊：0-否 1-是
     */
    private Integer isEmergency;
}