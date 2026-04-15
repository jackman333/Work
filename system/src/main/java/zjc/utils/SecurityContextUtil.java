package zjc.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import zjc.exception.BusinessException;
import zjc.filter.JwtTokenFilter;

import java.util.function.Supplier;

/**
 * 安全上下文工具类：获取登录用户信息
 * 支持在异步环境中手动设置和清除 SecurityContext
 */
public class SecurityContextUtil {
    
    /**
     * 获取当前登录用户的ID
     */
    public static Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getDetails() == null) {
            throw new BusinessException(401, "未获取到登录用户信息，请重新登录");
        }

        JwtTokenFilter.UserAuthDetails details = (JwtTokenFilter.UserAuthDetails) authentication.getDetails();
        if (details.getUserid() == null) {
            throw new BusinessException(401, "用户ID为空，请重新登录");
        }
        return details.getUserid();
    }

    /**
     * 获取当前登录用户的类型（STAFF/OWNER）
     */
    public static String getCurrentUserType() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getDetails() == null) {
            throw new BusinessException(401, "未获取到登录用户信息，请重新登录");
        }
        JwtTokenFilter.UserAuthDetails details = (JwtTokenFilter.UserAuthDetails) authentication.getDetails();
        return details.getType();
    }

    /**
     * 获取当前登录用户名
     */
    public static String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new BusinessException(401, "未获取到登录用户信息，请重新登录");
        }
        return authentication.getName();
    }
    
    /**
     * 获取当前 SecurityContext
     */
    public static SecurityContext getSecurityContext() {
        return SecurityContextHolder.getContext();
    }
    
    /**
     * 设置 SecurityContext
     */
    public static void setSecurityContext(SecurityContext context) {
        SecurityContextHolder.setContext(context);
    }
    
    /**
     * 清除 SecurityContext
     */
    public static void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }
    
    /**
     * 在指定的 SecurityContext 中执行任务
     * @param context SecurityContext
     * @param task 要执行的任务
     * @param <T> 返回值类型
     * @return 任务执行结果
     */
    public static <T> T runWithContext(SecurityContext context, Supplier<T> task) {
        SecurityContext originalContext = SecurityContextHolder.getContext();
        try {
            SecurityContextHolder.setContext(context);
            return task.get();
        } finally {
            SecurityContextHolder.setContext(originalContext);
        }
    }
    
    /**
     * 在指定的 SecurityContext 中执行任务（无返回值）
     * @param context SecurityContext
     * @param task 要执行的任务
     */
    public static void runWithContext(SecurityContext context, Runnable task) {
        SecurityContext originalContext = SecurityContextHolder.getContext();
        try {
            SecurityContextHolder.setContext(context);
            task.run();
        } finally {
            SecurityContextHolder.setContext(originalContext);
        }
    }
    
    /**
     * 判断当前是否有认证信息
     */
    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated();
    }
}
