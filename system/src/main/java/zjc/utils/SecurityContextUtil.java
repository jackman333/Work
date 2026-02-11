package zjc.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import zjc.filter.JwtTokenFilter;

/**
 * 安全上下文工具类：获取登录用户信息
 */
public class SecurityContextUtil {
    /**
     * 获取当前登录用户的ID
     */
    public static Long getCurrentUserId() {
        // 1. 获取认证对象
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getDetails() == null) {
            throw new RuntimeException("未获取到登录用户信息");
        }

        // 2. 强转自定义详情类，获取用户ID
        JwtTokenFilter.UserAuthDetails details = (JwtTokenFilter.UserAuthDetails) authentication.getDetails();
        if (details.getUserid() == null) {
            throw new RuntimeException("用户ID为空");
        }
        return details.getUserid();
    }

    /**
     * 获取当前登录用户的类型（STAFF/OWNER）
     */
    public static String getCurrentUserType() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getDetails() == null) {
            throw new RuntimeException("未获取到登录用户信息");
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
            throw new RuntimeException("未获取到登录用户信息");
        }
        return authentication.getName();
    }
}
