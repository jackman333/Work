package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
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
    Page<DoctorScheduleVo> selectPageList(Page<DoctorScheduleVo> page, @Param("date") LocalDate date);
    String selectbydoctorid(@Param("doctorId") Long doctorId, @Param("scheduleId") Long scheduleId);

    int addAppointment(Appointment appointment);

    int updateSchedule(Long scheduleId);

    Page<AppointmentVo> selectappointments(Page<AppointmentVo> page, @Param("ownerId") Long ownerId);
    Page<AppointmentVo> selectdoctorappointments(Page<AppointmentVo> page, @Param("userId") Long userId);
    void cancelAppointment(Appointment appointment);

    Long selectappointment(@Param("AppointmentNo") String AppointmentNo);

    void cancelbooked_count(Long scheduleId);

    void confineAppointment(String appointmentNo);
    AppointmentStatus selectappointmentstatus(String appointmentNo);

    List<Appointment> findExpiredAppointments(@Param("today") LocalDate today, @Param("nowOrder") int nowOrder);

    void updateStatus(@Param("appointmentNo") String appointmentNo, @Param("appointmentStatus") AppointmentStatus appointmentStatus);

    Appointment selectByAppointmentNo(String appointmentNo);

    Page<AppointmentVo> selecttodayappintment(Page<AppointmentVo> page, @Param("date") LocalDate date);
    
    @Select("select count(*) from consultation where status='WAITING' and visit_date=#{date}")
    Long selectwaitappintment(LocalDate date);
    
    Page<AppointmentVo> selectdoctortodayappointments(Page<AppointmentVo> page, @Param("currentUserId") Long currentUserId, @Param("date") LocalDate date);
    
    @Select("select count(*) from consultation where status='WAITING' and doctor_id= #{currentUserId} and visit_date= #{date}")
    Long selectdoctorwaitappintment(Long currentUserId, LocalDate date);
    
    Page<AppointmentVo> selectconfineappintment(Page<AppointmentVo> page, @Param("date") LocalDate date);
}
