package zjc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import zjc.Dto.UserAddDTO;
import zjc.Vo.PageResult;
import zjc.annotation.Log;
import zjc.entity.PetOwner;
import zjc.service.UserService;
import zjc.entity.DoctorSchedule;
import zjc.entity.User;
import zjc.result.Result;
import zjc.utils.SecurityContextUtil;
import zjc.vo.DoctorSimpleVo;
import zjc.vo.ScheduleListVo;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    @Log(operation = "新增员工")
    @PreAuthorize("hasAuthority('sys:user:add')")
    @PostMapping("add")
    public Result<User> add(@RequestBody UserAddDTO dto) {
        userService.addWithRole(dto);
        return Result.success();
    }

    //根据ID查询单条用户信息
    @PreAuthorize("hasAuthority('sys:info:query')")
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable("id") Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.fail("用户不存在或已删除");
        }
        return Result.success(user);
    }

    /*
     * 分页查询宠物主人列表
     */
    @PreAuthorize("hasAuthority('sys:role:list')")
    @GetMapping("/list")
    public Result<PageResult<PetOwner>> ownerlistPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
             )
    {
        PageResult<PetOwner> pageResult = userService.ownerlistPage(pageNum, pageSize);
        return Result.success(pageResult);
    }


    //分页查询用户列表
    @PreAuthorize("hasAuthority('sys:user:list')")
    @GetMapping("/page")
    public Result<PageResult<User>> listPage(
            @RequestParam(defaultValue = "1") Integer pageNum, // 默认第1页
            @RequestParam(defaultValue = "10") Integer pageSize // 默认每页10条
    ) {
        PageResult<User> pageResult = userService.listPage(pageNum, pageSize);
        return Result.success(pageResult);
    }

    //修改用户信息(公用接口)

    @Log(operation = "修改用户信息")
    @PreAuthorize("hasAuthority('sys:info:update')")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody User user) {
        boolean success = userService.update(user);
        if (success) {
            return Result.success();
        }
        return Result.fail("修改失败，请检查用户ID是否存在");
    }
    /*
    删除用户（逻辑删除）
     */
    @Log(operation = "删除用户")
    @PreAuthorize("hasAuthority('sys:user:delete')")
    @DeleteMapping("/delete/{id}")
    public Result<Void> removeById(@PathVariable("id") Long id) {
        boolean success = userService.removeById(id);
        if (success) {
            return Result.success();
        }
        return Result.fail("删除失败，请检查用户ID是否存在");
    }

    /*
    员工操作
     */

    //员工查询
    @PreAuthorize("hasAuthority('sys:info:query')")
    @GetMapping("/find")
    public Result<User> getById() {
        Long userid=SecurityContextUtil.getCurrentUserId();
        User user = userService.getById(userid);
        if (user == null) {
            return Result.fail("用户不存在或已删除");
        }
        return Result.success(user);
    }


    /*
    业务管理
     */

    //新增排班医生
    @Log(operation = "新增医生排班")
    @PreAuthorize("hasAuthority('sys:info:add')")
    @PostMapping("addshedule")
    public Result AddShedule(@RequestBody DoctorSchedule doctorSchedule) {
        return userService.addshedule(doctorSchedule);
    }
    /*
    admin查询可用医生
     */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/doctors")
    public Result<List<DoctorSimpleVo>> getDoctors() {
        return Result.success(userService.getAvailableDoctors());
    }
    /*
    admin查询排班
     */
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/schedule/list")
    public Result<PageResult<ScheduleListVo>> getScheduleList(
            @RequestParam(required = false) String doctorName,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate scheduleDate,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(userService.getScheduleList(doctorName, scheduleDate, pageNum, pageSize));
    }

    /*
    admin修改排班
     */
    @Log(operation = "修改医生排班")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @PutMapping("/schedule")
    public Result updateSchedule(@RequestBody DoctorSchedule doctorSchedule) {
        return userService.updateSchedule(doctorSchedule);
    }

    /*
    admin删除排班
     */
    @Log(operation = "删除医生排班")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @DeleteMapping("/schedule/{id}")
    public Result deleteSchedule(@PathVariable Long id) {
        return userService.deleteSchedule(id);
    }

}
