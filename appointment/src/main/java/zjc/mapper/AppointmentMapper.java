package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import zjc.constant.AppointmentStatus;
import zjc.entity.Appointment;
import zjc.vo.AppointmentVo;
import zjc.vo.DoctorScheduleVo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {
    List<DoctorScheduleVo> selectPageList(LocalDate  date);
    String selectbydoctorid(Long doctorId, Long scheduleId);

    int addAppointment(Appointment appointment);

    int updateSchedule(Long scheduleId);

    List<AppointmentVo> selectappointments(Long  ownerId);
    List<AppointmentVo> selectdoctorappointments(Long  userId);
    void cancelAppointment(Appointment appointment);

    Long selectappointment(String  AppointmentNo);

    void cancelbooked_count(Long scheduleId);

    void confineAppointment(String appointmentNo);
    AppointmentStatus selectappointmentstatus(String appointmentNo);

    List<Appointment> findExpiredAppointments(LocalDate today, int nowOrder);

    void updateStatus(String appointmentNo, AppointmentStatus appointmentStatus);

}
