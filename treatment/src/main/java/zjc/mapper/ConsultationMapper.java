package zjc.mapper;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import zjc.entity.Appointment;
import zjc.entity.Consultation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ConsultationMapper extends BaseMapper<Consultation> {

    Appointment getByAppointmentNo(String appointmentNo);

    @Update("update appointment set status='COMPLETED' where id=#{appointmentId}")
    void updateapstatus(Long appointmentId);

    @Update("update consultation  set diagnosis_result=#{diagnosisResult},treatment_advice=#{treatmentAdvice} where consultation_no=#{consultationNo}")
    void Treat(Consultation consultation);
    @Update("update consultation set status=#{status},end_time=#{endTime} where id= #{id}")
    void UpdateStatus(Consultation consultation);
    
    Page<Consultation> selectfinishtoday(Page<Consultation> page, LocalDateTime time);
}




