package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import zjc.Vo.PageResult;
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

    Appointment selectByAppointmentNo(String appointmentNo);

    @Select("select * from appointment where appointment_date=#{date} and status='PENDING'")
    List<AppointmentVo> selecttodayappintment(LocalDate date);
    @Select("select count(*) from consultation where status='WAITING' and visit_date=#{date}")
    Long selectwaitappintment(LocalDate date);
    @Select("select * from appointment where status='PENDING' and doctor_id=#{currentUserId} and appointment_date=#{date}")
    List<AppointmentVo> selectdoctortodayappointments(Long currentUserId, LocalDate date);
    @Select("select count(*) from consultation where status='WAITING' and doctor_id= #{currentUserId} and visit_date= #{date}")
    Long selectdoctorwaitappintment(Long currentUserId, LocalDate date);
    @Select("select count(*) from appointment where status='CONFIRMED' and appointment_date= #{date}")
    List<AppointmentVo> selectconfineappintment(LocalDate now);
}
