package zjc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import zjc.Vo.PageResult;
import zjc.dto.AppointmentDto;
import zjc.entity.Appointment;
import zjc.entity.DoctorSchedule;
import zjc.entity.PetAddDTO;
import zjc.entity.PetOwner;
import zjc.result.Result;
import zjc.service.AppointMentService;
import zjc.vo.DoctorScheduleVo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

@RestController
@RequestMapping("/appointment")
public class AppointMentController {
    @Autowired
    private AppointMentService appointMentService;

    /*
    预约流程
     */

    //查看医生排班
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @GetMapping("/page")
    public Result<PageResult<DoctorScheduleVo>> DoctorSchedulelist(
            @RequestParam LocalDate date,
            @RequestParam(defaultValue = "1") Integer pageNum, // 默认第1页
            @RequestParam(defaultValue = "10") Integer pageSize // 默认每页10条
    ) {
        PageResult<DoctorScheduleVo> pageResult = appointMentService.listPage(date,pageNum, pageSize);
        if (pageResult.getTotal() == 0)
        {
            return Result.fail("当日无医生排班");
        }
        return Result.success(pageResult);
    }
    //预约医生
    @PostMapping("/add")
    @PreAuthorize("hasRole('ROLE_OWNER')")
    public Result<Boolean> AddAppointment(@Validated @RequestBody AppointmentDto appointmentDto) {
        appointMentService.addAppointment(appointmentDto);
        return Result.success();
    }
    //查看预约
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @GetMapping("/get")
    public Result<PageResult<PetOwner>> getMyAppointments(
            @RequestParam(defaultValue = "1") Integer pageNum, // 默认第1页
            @RequestParam(defaultValue = "10") Integer pageSize // 默认每页10条
    ) {
        return Result.success();
    }
    //取消预约
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @PutMapping("/cancel")
    public Result<Void> CancelAppointment(@RequestBody PetOwner petOwner) {
        return Result.fail("修改失败，请检查ID是否存在");
    }

}
