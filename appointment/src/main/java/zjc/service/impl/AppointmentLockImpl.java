package zjc.service.impl;

import lombok.AllArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import zjc.annotation.Log;
import zjc.dto.AppointmentDto;
import zjc.result.Result;
import zjc.service.AppointMentService;

import java.util.concurrent.TimeUnit;
/*
Redisson锁实现
 */

@Component
public class AppointmentLockImpl{

    private final RedissonClient redissonClient;
    private final AppointMentService appointmentService;

    public AppointmentLockImpl(RedissonClient redissonClient, @Lazy AppointMentService appointmentService) {
        this.redissonClient = redissonClient;
        this.appointmentService = appointmentService;
    }

    public Result AddRedissonLock(AppointmentDto appointmentDto) {
        // 定义锁的key（粒度：医生ID + 预约日期 + 预约时段）
        String lockKey = String.format("appointment:doctor:%s:date:%s:timeslot:%s",
                appointmentDto.getDoctorId(),
                appointmentDto.getAppointmentDate(),
                appointmentDto.getTimeSlot());
        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 获取锁：等待10秒，锁自动过期30秒（Redisson默认开启看门狗，自动续期）
            boolean lockAcquired = lock.tryLock(10,30,TimeUnit.SECONDS);
//            System.out.println("lockKey：" + lockKey + "，获取锁结果：" + lockAcquired);
            if (!lockAcquired) {
                // 获取锁失败，返回友好提示
                throw new RuntimeException("预约繁忙，请稍后重试！");
            }
            // 调用带事务的内部方法处理业务逻辑
            String appointmentNo = appointmentService.addAppointment(appointmentDto);
            return Result.success(appointmentNo);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("预约请求被中断，请重试！");
        } catch (Exception e) {
            // 业务异常，统一返回
            return Result.fail("预约失败：" + e.getMessage());
        } finally {
            // 锁释放检查（只有当前线程持有锁时才释放，避免误释放）
            if (lock.isHeldByCurrentThread()) {
                try {
                    lock.unlock();
                }catch (Exception e){
                    throw new RuntimeException("释放锁异常：" + e.getMessage());
                }
            }
        }
    }
}
