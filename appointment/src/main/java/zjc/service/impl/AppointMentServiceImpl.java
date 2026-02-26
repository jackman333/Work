package zjc.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zjc.Vo.PageResult;
import zjc.constant.AppointmentStatus;
import zjc.dto.AppointmentDto;
import zjc.entity.Appointment;
import zjc.mapper.AppointmentMapper;
import zjc.result.Result;
import zjc.service.AppointMentService;
import zjc.utils.OrderNoGenerator;
import zjc.utils.SecurityContextUtil;
import zjc.vo.AppointmentVo;
import zjc.vo.DoctorScheduleVo;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
@Slf4j
@Service
public class AppointMentServiceImpl implements AppointMentService {
    @Autowired
    private AppointmentMapper AppointmentMapper;
    @Autowired
    private AppointmentLockImpl appointmentLock;
    /*
    主人查看医生排班
     */
    @Override
    public PageResult<DoctorScheduleVo> listPage(LocalDate date, Integer pageNum, Integer pageSize) {
        // 1. 开启分页（PageHelper核心）
        PageHelper.startPage(pageNum, pageSize);
        //查询排班及对应医生信息
        List<DoctorScheduleVo>  DoctorScheduleVos = AppointmentMapper.selectPageList(date);
        // 3. 封装分页信息
        PageInfo<DoctorScheduleVo> pageInfo = new PageInfo<>(DoctorScheduleVos);
        // 4. 构造分页结果返回
        return new PageResult<>(
                pageInfo.getTotal(), // 总记录数
                pageInfo.getPages(), // 总页数
                pageInfo.getList()   // 当前页数据
        );
    }


    /*
    主人预约医生
     */

    @Override
    public Result AddRedissonLock(AppointmentDto appointmentDto) {
        return appointmentLock.AddRedissonLock(appointmentDto);
    }

    @Transactional
    @Override
    public String addAppointment(AppointmentDto  appointmentDto) {
        // 1. 生成预约单号（格式：APT+年月日+3位随机数）
        String appointmentNo = OrderNoGenerator.generate("APT");
        log.info("生成预约单号：{}", appointmentNo);
        Appointment appointment = new Appointment();
        BeanUtils.copyProperties(appointmentDto, appointment);
        appointment.setAppointmentNo(appointmentNo);
        appointment.setOwnerId(SecurityContextUtil.getCurrentUserId());
        appointment.setCreateTime(LocalDateTime.now());
        //查看是否可以预约---排班状态+预约号剩余
        String status=AppointmentMapper.selectbydoctorid(appointment.getDoctorId(),appointment.getScheduleId());
        //常量在前避免空指针
        if (!"AVAILABLE".equals(status))
        {
            throw new RuntimeException("医生状态异常或预约已满");
        }
        // 2. 设置默认状态（待确认）
        appointment.setStatus(AppointmentStatus.PENDING);
        // 3. 调用Mapper插入数据
        int insertResult=AppointmentMapper.addAppointment(appointment);
        if (insertResult != 1) {
            throw new RuntimeException("预约单插入失败");
        }
        // 4. 修改排班数据
        int updateres=AppointmentMapper.updateSchedule(appointment.getScheduleId());
        if (updateres!=1)
        {
            throw new RuntimeException("号源已被约满，预约失败");
        }
        // 5. 返回预约单号
        return appointmentNo;
    }


    /*
    主人/医生查看预约
     */

    @Override
    public Result GetMyAppointments(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        //根据身份id获取预约单
        Long userId=SecurityContextUtil.getCurrentUserId();
        String type=SecurityContextUtil.getCurrentUserType();
        List<AppointmentVo> appointmentVos;
        try {
            if (!"STAFF".equals(type)) {
                appointmentVos = AppointmentMapper.selectappointments(userId);
            } else {
                appointmentVos = AppointmentMapper.selectdoctorappointments(userId);
            }
            PageInfo<AppointmentVo> pageInfo = new PageInfo<>(appointmentVos);
            // 4. 构造分页结果返回
            PageResult<AppointmentVo> pageResult = new PageResult<>(
                    pageInfo.getTotal(), // 总记录数
                    pageInfo.getPages(), // 总页数
                    pageInfo.getList()   // 当前页数据
            );
            if (pageResult.getList().isEmpty())
            {
                throw new RuntimeException("没有预约记录");
            }
            return Result.success(pageResult);
        }catch (Exception e)
        {
            log.error("查询预约失败",e.getMessage());
            throw new RuntimeException("查询预约失败："+e.getMessage());
        }
    }

    /*
    主人/医生取消预约
     */

    @Transactional
    @Override
    public Result cancelAppointment(Long appointmentid) {
        try {
            Appointment appointment=AppointmentMapper.selectById(appointmentid);
            //预约状态检测
            if (appointment==null)
            {
                throw new RuntimeException("预约不存在");
            }
            if (!appointment.getStatus().equals(AppointmentStatus.PENDING)&&!appointment.getStatus().equals(AppointmentStatus.CONFIRMED))
            {
                throw new RuntimeException("预约无法取消");
            }
            //取消预约权限校验
            if (SecurityContextUtil.getCurrentUserType().equals("OWNER")) {
                if (!appointment.getOwnerId().equals(SecurityContextUtil.getCurrentUserId())) {
                    throw new RuntimeException("无权限取消预约");
                }
                AppointmentMapper.cancelAppointment(appointment);
                //修改排班数据
                Long scheduleId = AppointmentMapper.selectappointment(appointment.getAppointmentNo());
                AppointmentMapper.cancelbooked_count(scheduleId);
            }
            if (SecurityContextUtil.getCurrentUserType().equals("STAFF")){
                if (!appointment.getDoctorId().equals(SecurityContextUtil.getCurrentUserId()))
                {
                    throw new RuntimeException("无权限取消预约");
                }
                AppointmentMapper.cancelAppointment(appointment);
                //修改排班数据
                Long scheduleId=AppointmentMapper.selectappointment(appointment.getAppointmentNo());
                AppointmentMapper.cancelbooked_count(scheduleId);
            }
        }
        catch (Exception e)
        {
            return Result.fail("取消预约失败");
        }
        return Result.success("取消预约成功");
    }


    /*
    医生确认预约
     */
    @Transactional
    @Override
    public Result confineAppointment(String appointmentNo) {
        try {
            AppointmentStatus status=AppointmentMapper.selectappointmentstatus(appointmentNo);
            if (status==null)
            {
                throw new RuntimeException("预约不存在");
            }
            if (status.equals(AppointmentStatus.CANCELLED)){
                throw new RuntimeException("预约已取消");
            }
            if (!status.equals(AppointmentStatus.PENDING))
            {
                throw new RuntimeException("预约状态异常，无法确认");
            }
            //确认预约
            AppointmentMapper.confineAppointment(appointmentNo);
            //todo 通知医生和主人预约成功？
        }catch (Exception e)
            {
            return Result.fail("确认预约失败: "+e.getMessage());
        }
        return Result.success("确认预约成功");
    }
    /*
    定时任务清理过期预约
     */
    // 每天0点、12点、18点执行（时段切换点）
    @Scheduled(cron = "0 0 0,12,18 * * ?")
    @Transactional
    public void expireTask() {
        LocalDate today = LocalDate.now();
        int nowOrder = getCurrentOrder();
        // 返回值含义：当前已过去的时段阈值
        // 2 = 上午已结束（当前是下午或更晚）
        // 3 = 下午已结束（当前是晚上或更晚）
        // 4 = 晚上已结束（当前是第二天凌晨）


        // 查询并批量更新
        List<Appointment> list = AppointmentMapper.findExpiredAppointments(today, nowOrder);

        for (Appointment apt : list) {
            // 更新状态
            AppointmentMapper.updateStatus(apt.getAppointmentNo(),AppointmentStatus.EXPIRED);
            // 修改排班数据--复用取消预约逻辑
            AppointmentMapper.cancelbooked_count(apt.getScheduleId());
            log.info("预约[{}]已过期", apt.getAppointmentNo());
        }
    }

    /*
    获取当前时段
     */
    private int getCurrentOrder() {
        LocalTime t = LocalTime.now();
        if (t.isBefore(LocalTime.NOON)) return 2;      // 12点前，上午已结束
        if (t.isBefore(LocalTime.of(18,0))) return 3;  // 18点前，下午已结束
        return 4;  // 晚上已结束（实际上晚上结束就是第二天了）
    }

    /*
    查询今日预约（医生和管理员）
     */
    @Override
    public Result selecttodayappintment() {
        try {
            PageHelper.startPage(1,10);
            List<AppointmentVo> appointmentVoList;
            //区分医生和管理员
            if (!SecurityContextUtil.getCurrentUsername().equals("admin")) {
                appointmentVoList=AppointmentMapper.selectdoctortodayappointments(SecurityContextUtil.getCurrentUserId(),LocalDate.now());
            }else {
                appointmentVoList = AppointmentMapper.selecttodayappintment(LocalDate.now());
            }
            PageInfo<AppointmentVo> pageInfo = new PageInfo<>(appointmentVoList);
            PageResult<AppointmentVo> pageResult =  new PageResult<>(
                    pageInfo.getTotal(), // 总记录数
                    pageInfo.getPages(), // 总页数
                    pageInfo.getList()   // 当前页数据
            );
            return Result.success(pageResult);
        }
        catch (Exception e)
        {
            return Result.fail("查询今日预约失败");
        }
    }
    /*
    查询今日待诊数（医生和管理员）
     */
    @Override
    public Result selectwaitappintment() {
        Long num;
        try {
            if (!"admin".equals(SecurityContextUtil.getCurrentUsername())){
                num = AppointmentMapper.selectdoctorwaitappintment(SecurityContextUtil.getCurrentUserId(),LocalDate.now());

            }else {
                num=AppointmentMapper.selectwaitappintment(LocalDate.now());
            }
            Long count=num;
            return Result.success(count);
        } catch (Exception e)
        {
            log.error("查询待今日待诊数失败: {}", e.getMessage());
            return Result.fail("查询待今日待诊数失败");
        }
    }

    /*
    护士查询今日预约未登记数
     */
    @Override
    public Result selectconfineappintment() {
        try {
            PageHelper.startPage(1,10);
            List< AppointmentVo> appointmentVoList=AppointmentMapper.selectconfineappintment(LocalDate.now());
            PageInfo<AppointmentVo> pageInfo = new PageInfo<>(appointmentVoList);
            PageResult<AppointmentVo> pageResult =  new PageResult<>(
                    pageInfo.getTotal(), // 总记录数
                    pageInfo.getPages(), // 总页数
                    pageInfo.getList()   // 当前页数据
            );
            return Result.success(pageResult);
        } catch (Exception e)
        {
            log.error("查询今日未登记数失败: {}", e.getMessage());
            return Result.fail("查询今日未登记数失败");
        }
    }
}
