package zjc.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import zjc.entity.Appointment;
import zjc.entity.Consultation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import zjc.vo.ConsultationListVo;
import zjc.vo.DoctorConsultationVo;
import zjc.vo.DoctorScheduleVo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ConsultationMapper extends BaseMapper<Consultation> {

    Appointment getByAppointmentNo(String appointmentNo);

    @Select("SELECT * FROM consultation WHERE consultation_no = #{consultationNo}")
    Consultation selectByConsultationNo(String consultationNo);

    @Select("SELECT c.consultation_no, p.pet_name, u.real_name as doctor_name, c.visit_date, c.status, " +
            "c.diagnosis_result, " +
            "CASE WHEN pr.id IS NOT NULL THEN 1 ELSE 0 END as has_prescription, " +
            "CASE WHEN its.id IS NOT NULL THEN 1 ELSE 0 END as has_test_sheet " +
            "FROM consultation c " +
            "LEFT JOIN pet p ON c.pet_id = p.id " +
            "LEFT JOIN sys_user u ON c.doctor_id = u.id " +
            "LEFT JOIN prescription pr ON c.id = pr.consultation_id " +
            "LEFT JOIN inspection_test_sheet its ON c.id = its.consultation_id " +
            "WHERE c.owner_id = #{ownerId} " +
            "ORDER BY c.visit_date DESC")
    Page<ConsultationListVo> selectByOwnerId(Page<ConsultationListVo> page, @Param("ownerId") Long ownerId);

    @Update("update appointment set status='COMPLETED' where id=#{appointmentId}")
    void updateapstatus(Long appointmentId);

    @Update("update consultation  set diagnosis_result=#{diagnosisResult},treatment_advice=#{treatmentAdvice} where consultation_no=#{consultationNo}")
    void Treat(Consultation consultation);
    @Update("update consultation set status=#{status},end_time=#{endTime} where id= #{id}")
    void UpdateStatus(Consultation consultation);
    
    Page<Consultation> selectfinishtoday(Page<Consultation> page, LocalDateTime time);

    /**
     * 查询当日医生排班信息
     */
    Page<DoctorScheduleVo> selectTodayDoctorSchedule(Page<DoctorScheduleVo> page, @Param("date") LocalDate date);

    @Select("SELECT a.schedule_id FROM consultation c " +
            "JOIN appointment a ON c.appointment_id = a.id " +
            "WHERE c.id = #{consultationId}")
    Long selectScheduleIdByConsultationId(Long consultationId);

    /**
     * 医生查询今日接诊单列表
     */
    Page<DoctorConsultationVo> selectDoctorTodayConsultations(
            Page<DoctorConsultationVo> page, 
            @Param("doctorId") Long doctorId, 
            @Param("consultationNo") String consultationNo);
}




