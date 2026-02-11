package zjc.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import zjc.entity.Appointment;
import zjc.vo.DoctorScheduleVo;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface AppointmentMapper {
    List<DoctorScheduleVo> selectPageList(LocalDate  date);
    @Select("select status from doctor_schedule where doctor_id=#{doctorId}")
    String selectbydoctorid(Long doctorId);

    void addAppointment(Appointment appointment);

}
