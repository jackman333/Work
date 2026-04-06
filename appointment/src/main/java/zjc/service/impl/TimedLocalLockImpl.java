package zjc.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import zjc.dto.AppointmentDto;
import zjc.result.Result;
import zjc.service.AppointMentService;

import java.time.LocalDate;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

@Slf4j
@Component
public class TimedLocalLockImpl {

    private final AppointMentService appointmentService;
    //锁容器
    private final ConcurrentHashMap<String, LockEntry> lockMap = new ConcurrentHashMap<>();
    
    private static final long LOCK_WAIT_TIME_SECONDS = 10;
    private static final long LOCK_TIMEOUT_SECONDS = 30;
    //最大锁数量
    private static final int MAX_LOCK_SIZE = 10000;
    //清理线程的执行间隔
    private static final long CLEANUP_INTERVAL_SECONDS = 10;

    public TimedLocalLockImpl(@Lazy AppointMentService appointmentService) {
        this.appointmentService = appointmentService;
        startCleanupThread();
    }

    public Result addLocalLock(AppointmentDto appointmentDto) {
        //构建锁的key
        String lockKey = buildLockKey(appointmentDto);
        //获取/创建锁
        LockEntry entry = lockMap.computeIfAbsent(lockKey, k -> new LockEntry());
        //共享变量，保证多线程可见性
        boolean acquired = false;
        try {
            //尝试获取锁
            acquired = entry.lock.tryLock(LOCK_WAIT_TIME_SECONDS, TimeUnit.SECONDS);
            if (!acquired) {
                log.warn("获取锁超时: lockKey={}", lockKey);
                return Result.fail("预约繁忙，请稍后重试！");
            }
            //获取锁成功
            entry.acquireTime = System.currentTimeMillis();
            entry.holderThread = Thread.currentThread().getName();
            log.debug("获取锁成功: lockKey={}, holder={}", lockKey, entry.holderThread);
            //添加锁信息
            String appointmentNo = appointmentService.addAppointment(appointmentDto);
            return Result.success(appointmentNo);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取锁被中断: lockKey={}", lockKey, e);
            return Result.fail("预约请求被中断，请重试！");
        } catch (Exception e) {
            log.error("预约业务处理失败: lockKey={}", lockKey, e);
            return Result.fail("预约失败：" + e.getMessage());
        } finally {
            //释放锁
            if (acquired && entry.lock.isHeldByCurrentThread()) {
                entry.lock.unlock();
                entry.acquireTime = 0;
                entry.holderThread = null;
                log.debug("释放锁成功: lockKey={}", lockKey);
                //清理空闲锁
                cleanUpIdleLock(lockKey, entry);
            }
        }
    }
    /*
    * 构建锁的key（锁粒度    apt:医生ID:日期:时段）
     */
    private String buildLockKey(AppointmentDto dto) {
        return String.format("apt:%d:%s:%s",
                dto.getDoctorId(),
                dto.getAppointmentDate(),
                dto.getTimeSlot());
    }
    /*
    * 启动清理线程
     */
    private void startCleanupThread() {
        Thread cleanupThread = new Thread(() -> {
            //循环线程检查锁过期
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    //休眠10s后再次检查
                    TimeUnit.SECONDS.sleep(CLEANUP_INTERVAL_SECONDS);
                    cleanupExpiredLocks();
                } catch (InterruptedException e) {
                    //线程被中断
                    Thread.currentThread().interrupt();
                    log.info("锁清理线程被中断，退出");
                    break;
                } catch (Exception e) {
                    log.error("锁清理过程发生异常", e);
                }
            }
        }, "appointment-lock-cleanup");
        //设置为守护线程
        cleanupThread.setDaemon(true);
        cleanupThread.start();
        log.info("预约锁清理守护线程已启动");
    }
    /*
    * 清理过期的锁
     */
    private void cleanupExpiredLocks() {
        long now = System.currentTimeMillis();
        long timeoutMillis = LOCK_TIMEOUT_SECONDS * 1000;
        int expiredCount = 0;
        //遍历锁容器的锁
        for (ConcurrentHashMap.Entry<String, LockEntry> entry : lockMap.entrySet()) {
            LockEntry lockEntry = entry.getValue();
            //检查是否超时
            if (lockEntry.acquireTime > 0 && now - lockEntry.acquireTime > timeoutMillis) {
                log.warn("检测到超时锁: key={}, holder={}, 持有时长={}ms, 强制释放", 
                        entry.getKey(), 
                        lockEntry.holderThread,
                        now - lockEntry.acquireTime);
                try {
                    //强制释放锁
                    if (lockEntry.lock.isLocked() && lockEntry.lock.isHeldByCurrentThread()) {
                        lockEntry.lock.unlock();
                    }
                    lockEntry.acquireTime = 0;
                    lockEntry.holderThread = null;
                    expiredCount++;
                } catch (Exception e) {
                    log.error("释放超时锁失败: key={}", entry.getKey(), e);
                }
            }
        }
        
        if (expiredCount > 0) {
            log.info("本次清理超时锁数量: {}", expiredCount);
        }
    }
    /*
    * 清理空闲锁
     */
    private void cleanUpIdleLock(String key, LockEntry entry) {
        //锁数量超过最大限制且没有等待的线程，则清理
        if (lockMap.size() > MAX_LOCK_SIZE && !entry.lock.hasQueuedThreads()) {
            lockMap.remove(key, entry);
            log.debug("清理空闲锁: key={}, 当前锁数量={}", key, lockMap.size());
        }
    }
    //获取锁状态
    public int getLockMapSize() {
        return lockMap.size();
    }

//    public LockStats getLockStats() {
//        int totalLocks = lockMap.size();
//        int activeLocks = 0;
//        int waitingThreads = 0;
//
//        for (LockEntry entry : lockMap.values()) {
//            if (entry.acquireTime > 0) {
//                activeLocks++;
//            }
//            waitingThreads += entry.lock.getQueueLength();
//        }
//
//        return new LockStats(totalLocks, activeLocks, waitingThreads);
//    }
    /*
    * 锁的元数据
     */
    public static class LockEntry {
        //设置锁为公平锁
        final ReentrantLock lock = new ReentrantLock(true);
        volatile long acquireTime = 0;
        volatile String holderThread = null;
    }
    //锁状态定义
//    public static class LockStats {
//        private final int totalLocks;
//        private final int activeLocks;
//        private final int waitingThreads;
//
//        public LockStats(int totalLocks, int activeLocks, int waitingThreads) {
//            this.totalLocks = totalLocks;
//            this.activeLocks = activeLocks;
//            this.waitingThreads = waitingThreads;
//        }
//
//        public int getTotalLocks() { return totalLocks; }
//        public int getActiveLocks() { return activeLocks; }
//        public int getWaitingThreads() { return waitingThreads; }
//
//        @Override
//        public String toString() {
//            return String.format("LockStats{total=%d, active=%d, waiting=%d}",
//                    totalLocks, activeLocks, waitingThreads);
//        }
//    }
}
