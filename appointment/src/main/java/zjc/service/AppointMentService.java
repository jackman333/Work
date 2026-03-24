package zjc.service;

import zjc.Vo.PageResult;
import zjc.dto.AppointmentDto;
import zjc.entity.Appointment;
import zjc.result.Result;
import zjc.vo.AppointmentVo;
import zjc.vo.DoctorScheduleVo;

import java.time.LocalDate;

public interface AppointMentService {

    PageResult<DoctorScheduleVo> listPage(LocalDate date, Integer pageNum, Integer pageSize);
    Result AddRedissonLock(AppointmentDto appointmentDto);
    Result AddLocalLock(AppointmentDto appointmentDto);
    String addAppointment(AppointmentDto appointmentDto);

    Result GetMyAppointments(Integer pageNum, Integer pageSize);

    Result cancelAppointment(Long appointmentId);

    Result confineAppointment(String appointmentNo);

    Result selecttodayappintment();

    Result selectwaitappintment();

    Result selectconfineappintment();
}
