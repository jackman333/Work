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
    private RedissonClient redissonClient;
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

    // 外层方法：加分布式锁，调用添加了事务的方法
    public Result AddRedissonLock(AppointmentDto appointmentDto) {
        // 1. 定义锁的key（粒度：医生ID + 预约日期 + 预约时段，精准锁，避免锁粒度太大）
        String lockKey = String.format("appointment:doctor:%s:date:%s:timeslot:%s",
                appointmentDto.getDoctorId(),
                appointmentDto.getAppointmentDate(),
                appointmentDto.getTimeSlot());
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 2. 获取锁：等待10秒，锁自动过期30秒（Redisson默认开启看门狗，自动续期）
            boolean lockAcquired = lock.tryLock(10, 30, TimeUnit.SECONDS);
//            System.out.println("lockKey：" + lockKey + "，获取锁结果：" + lockAcquired);
            if (!lockAcquired) {
                // 获取锁失败，返回友好提示
                throw new RuntimeException("预约繁忙，请稍后重试！");
            }
            // 3. 调用带事务的内部方法处理业务逻辑
            String appointmentNo = addAppointment(appointmentDto);
            return Result.success(appointmentNo);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("预约请求被中断，请重试！");
        } catch (Exception e) {
            // 业务异常，统一返回
            return Result.fail("预约失败：" + e.getMessage());
        } finally {
            // 4. 确保锁释放（只有当前线程持有锁时才释放，避免误释放）
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
    @Transactional
    @Override
    public String addAppointment(AppointmentDto  appointmentDto) {
        // 1. 生成预约单号（格式：APT+年月日+3位随机数）
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(new Date());
        String randomNum = String.format("%03d", new Random().nextInt(999));
        String appointmentNo = "APT" + dateStr + randomNum;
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
            return Result.fail("查询预约失败："+e.getMessage());
        }
    }

    /*
    主人/医生取消预约
     */

    @Transactional
    @Override
    public Result cancelAppointment(Appointment appointment) {
        try {
            AppointmentMapper.cancelAppointment(appointment);
            //修改排班数据
            Long scheduleId=AppointmentMapper.selectappointment(appointment.getAppointmentNo());
            AppointmentMapper.cancelbooked_count(scheduleId);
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
            if (status.equals(AppointmentStatus.CANCELLED)){
                throw new RuntimeException("预约已取消");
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
        int nowOrder = getCurrentOrder();  // MORNING=1, AFTERNOON=2, EVENING=3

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

    private int getCurrentOrder() {
        LocalTime t = LocalTime.now();
        if (t.isBefore(LocalTime.NOON)) return 2;      // 12点前，上午已结束
        if (t.isBefore(LocalTime.of(18,0))) return 3;  // 18点前，下午已结束
        return 4;  // 晚上已结束（实际上晚上结束就是第二天了）
    }
}
