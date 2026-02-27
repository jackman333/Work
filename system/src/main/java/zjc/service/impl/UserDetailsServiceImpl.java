package zjc.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import zjc.entity.User;
import zjc.mapper.UserMapper;
import zjc.service.CacheService;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
/*
用户详情服务实现类
 */
@Slf4j
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CacheService cacheService;
    //缓存前缀
    private static final String CACHE_PREFIX = "user:";
    //缓存有效期
    private static final Duration CACHE_TTL = Duration.ofMinutes(30);
    /*
    根据用户名加载用户详情
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = cacheService.getOrLoad(
                CACHE_PREFIX + "info:" + username,
                User.class,
                () -> {
                    User u = userMapper.selectByUsername(username);
                    if (u == null) throw new UsernameNotFoundException("员工不存在");
                    return u;
                },
                CACHE_TTL
        );
        //获取用户权限
        List<GrantedAuthority> authorities = loadUserAuthorities(user.getId());
        //创建用户详情对象
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(), user.getPassword(), authorities);
    }
    /*
    根据用户id加载用户权限
     */
    @SuppressWarnings("unchecked")  // 忽略警告
    private List<GrantedAuthority> loadUserAuthorities(Long userId) {
        //缓存用户id和角色码
        List<String> roles = cacheService.getOrLoad(
                CACHE_PREFIX + "roles:" + userId,
                List.class,
                () -> userMapper.selectRoleCodesByUserId(userId),
                CACHE_TTL
        );
        //缓存用户id和权限码
        List<String> permissions = cacheService.getOrLoad(
                CACHE_PREFIX + "perms:" + userId,
                List.class,
                () -> userMapper.selectPermCodesByUserId(userId),
                CACHE_TTL
        );
        //创建权限列表
        List<GrantedAuthority> authorities = new ArrayList<>();
        if (roles != null) {
            roles.forEach(r -> authorities.add(new SimpleGrantedAuthority(r)));
        }
        if (permissions != null) {
            permissions.forEach(p -> authorities.add(new SimpleGrantedAuthority(p)));
        }
        //返回权限列表
        return authorities;
    }
    //清除用户缓存
    public void clearUserCache(String username) {
        cacheService.delete(CACHE_PREFIX + "info:" + username);
        log.info("清除用户缓存: {}", username);
    }
    //清除用户权限缓存
    public void clearUserAuthorityCache(Long userId) {
        cacheService.delete(CACHE_PREFIX + "roles:" + userId);
        cacheService.delete(CACHE_PREFIX + "perms:" + userId);
        log.info("清除对应用户的权限缓存", userId);
    }
    //清除所有用户缓存
    public void clearAllUserCache(Long userId, String username) {
        clearUserCache(username);
        clearUserAuthorityCache(userId);
    }
}

