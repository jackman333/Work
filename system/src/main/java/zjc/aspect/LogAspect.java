package zjc.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import zjc.annotation.Log;
import zjc.entity.SysOperationLog;
import zjc.service.SysOperationLogService;
import zjc.utils.SecurityContextUtil;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
/*
日志切面
 */
@Aspect
@Component
public class LogAspect {

    @Autowired
    private SysOperationLogService sysOperationLogService;

    //环绕通知
    @Around("@annotation(logAnnotation)")
    public Object around(ProceedingJoinPoint point, Log logAnnotation) throws Throwable {
        long startTime = System.currentTimeMillis();
        SysOperationLog operationLog = new SysOperationLog();
        Object result = null;
        //before
        try {
            //执行方法
            result = point.proceed();
            System.out.println("执行方法成功");
            //after
            //设置操作成功
            operationLog.setStatus(1);
        } catch (Throwable e) {
            operationLog.setStatus(0);
            //设置错误信息
            operationLog.setErrorMsg(e.getMessage());
            throw e;
        } finally {
            //计算耗时
            long costTime = System.currentTimeMillis() - startTime;
            operationLog.setCostTime(costTime);
            operationLog.setOperation(logAnnotation.operation());
            operationLog.setCreateTime(LocalDateTime.now());
            //获取请求信息
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                operationLog.setRequestUrl(request.getRequestURI());
                operationLog.setRequestMethod(request.getMethod());
                operationLog.setIp(getIpAddress(request));
            }

            try {
                operationLog.setUserId(SecurityContextUtil.getCurrentUserId());
                operationLog.setUsername(SecurityContextUtil.getCurrentUsername());
            } catch (Exception ignored) {
            }

            sysOperationLogService.saveLog(operationLog);
        }
        return result;
    }

    /*
    获取IP地址
     */
    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
