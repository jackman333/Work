package zjc.service;

import zjc.Vo.PageResult;
import zjc.dto.AppointmentDto;
import zjc.vo.DoctorScheduleVo;

import java.time.LocalDate;

public interface AppointMentService {

    PageResult<DoctorScheduleVo> listPage(LocalDate date, Integer pageNum, Integer pageSize);
    void addAppointment(AppointmentDto appointmentDto);
}
