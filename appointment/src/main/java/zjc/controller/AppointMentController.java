package zjc.controller;

import org.apache.ibatis.annotations.Param;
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
import zjc.vo.AppointmentVo;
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
    主人预约流程
     */

    //查看医生排班
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @GetMapping("owner/page")
    public Result<PageResult<DoctorScheduleVo>> DoctorSchedulelist(
            @RequestParam LocalDate date,
            @RequestParam(defaultValue = "1") Integer pageNum, // 默认第1页
            @RequestParam(defaultValue = "10") Integer pageSize // 默认每页10条
    ) {
        PageResult<DoctorScheduleVo> pageResult = appointMentService.listPage(date,pageNum, pageSize);
        if (pageResult.getTotal() == 0)
        {
            return Result.fail("该时间无医生排班");
        }
        return Result.success(pageResult);
    }
    //预约医生（分布式锁）
    @PostMapping("owner/add/redisson")
    @PreAuthorize("hasRole('ROLE_OWNER')")
    public Result AddAppointment(@Validated @RequestBody AppointmentDto appointmentDto) {
        Result result=appointMentService.AddRedissonLock(appointmentDto);
        return result;
    }
    
    //预约医生（本地锁）
    @PostMapping("owner/add")
    @PreAuthorize("hasRole('ROLE_OWNER')")
    public Result AddAppointmentLocalLock(@Validated @RequestBody AppointmentDto appointmentDto) {
        Result result=appointMentService.AddLocalLock(appointmentDto);
        return result;
    }
    //查看预约
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @GetMapping("owner/get")
    public Result<PageResult<AppointmentVo>> getMyAppointments(
            @RequestParam(defaultValue = "1") Integer pageNum, // 默认第1页
            @RequestParam(defaultValue = "10") Integer pageSize // 默认每页10条
    ) {
        Result result=appointMentService.GetMyAppointments(pageNum, pageSize);
        return result;
    }
    //取消预约
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @PutMapping("owner/cancel/{id}")
    public Result<Void> CancelAppointment(@PathVariable Long id) {
        Result result=appointMentService.cancelAppointment(id);
        return result;
    }

    /*
    医生处理预约
     */

    //查看预约
    @PreAuthorize("hasRole('ROLE_DOCTOR')")
    @GetMapping("doctor/get")
    public Result<PageResult<AppointmentVo>> getAppointments(
            @RequestParam(defaultValue = "1") Integer pageNum, // 默认第1页
            @RequestParam(defaultValue = "10") Integer pageSize // 默认每页10条
    ) {
        //复用主人的查看逻辑
        Result result=appointMentService.GetMyAppointments(pageNum, pageSize);
        return result;
    }
    //确认预约
    @PreAuthorize("hasRole('ROLE_DOCTOR')")
    @PutMapping("doctor/confine")
    public Result<Void> ConfineAppointment(@Param("appointmentNo") String appointmentNo) {
        Result result=appointMentService.confineAppointment(appointmentNo);
        return result;
    }

    //取消预约
    @PreAuthorize("hasRole('ROLE_DOCTOR')")
    @PutMapping("doctor/cancel/{id}")
    public Result<Void> CancelDoctorAppointment(@PathVariable Long id) {
        //复用主人的取消逻辑
        Result result=appointMentService.cancelAppointment(id);
        return result;
    }


    //管理员查看今日预约
    @PreAuthorize("hasAnyRole('ROLE_ADMIN')")
    @GetMapping("admin/get")
    public Result<PageResult<AppointmentVo>> getAllAppointments(){
        Result result=appointMentService.selecttodayappintment();
        return result;
    }

    //管理员查看今日待诊数
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("admin/get/wait")
    public Result<Integer> getWaitConsultations(){
        Result result=appointMentService.selectwaitappintment();
        return result;
    }


    //医生查看今日预约
    @PreAuthorize("hasRole('ROLE_DOCTOR')")
    @GetMapping("doctor/gettoday")
    public Result<PageResult<AppointmentVo>> getTodayAppointments(){
        Result result=appointMentService.selecttodayappintment();
        return result;
    }

    //医生查看今日待诊数
    @PreAuthorize("hasRole('ROLE_DOCTOR')")
    @GetMapping("doctor/get/todaywait")
    public Result<Integer> getWaitToday(){
        Result result=appointMentService.selectwaitappintment();
        return result;
    }
    //护士查看今日预约未登记数
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @GetMapping("nurse/get/todaywait")
    public Result<Integer> getWaitTodayNurse(){
        Result result=appointMentService.selectconfineappintment();
        return result;
    }
}
