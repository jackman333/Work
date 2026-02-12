package zjc.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import zjc.Vo.PageResult;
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
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class AppointMentServiceImpl implements AppointMentService {
    @Autowired
    private AppointmentMapper AppointmentMapper;
    @Autowired
    private RedissonClient redissonClient;
    /*
    查看医生排班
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
    预约医生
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
        appointment.setStatus("PENDING");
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
    查看预约
     */

    @Override
    public PageResult<AppointmentVo> GetMyAppointments(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        Long userId=SecurityContextUtil.getCurrentUserId();
        List<AppointmentVo>  appointmentVos = AppointmentMapper.selectappointments(userId);
        PageInfo<AppointmentVo> pageInfo = new PageInfo<>(appointmentVos);
        // 4. 构造分页结果返回
        return new PageResult<>(
                pageInfo.getTotal(), // 总记录数
                pageInfo.getPages(), // 总页数
                pageInfo.getList()   // 当前页数据
        );
    }
    /*
    取消预约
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
}
