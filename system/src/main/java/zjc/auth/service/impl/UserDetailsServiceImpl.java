package zjc.auth.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import zjc.auth.mapper.UserMapper;
import zjc.entity.User;
import zjc.enums.ResultCodeEnum;
import zjc.exception.BusinessException;
import zjc.auth.service.UserService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    private UserMapper userMapper;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
//        // 1. 根据用户名查用户
//        User sysUser = userService.getByUsername(username);
//        if (sysUser == null) {
//            throw new BusinessException(ResultCodeEnum.USER_NOT_EXIST);
//        }
//        // 2. 查用户的角色和权限（RBAC核心）
//        List<String> roleCodes = userService.getRoleCodesByUserId(sysUser.getId());
//        List<String> permCodes = userService.getPermCodesByUserId(sysUser.getId());
//        // 3. 封装权限列表（SpringSecurity必需，角色+权限统一封装）
//        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
//        roleCodes.forEach(role -> authorities.add(new SimpleGrantedAuthority(role)));
//        permCodes.forEach(perm -> authorities.add(new SimpleGrantedAuthority(perm)));
//        // 4. 返回SpringSecurity标准用户对象
//        return new org.springframework.security.core.userdetails.User(sysUser.getUsername(), sysUser.getPassword(), authorities);

        User user = userMapper.selectByUsername(username);
        if (user == null) throw new UsernameNotFoundException("员工不存在");

        // 查角色和权限
        List<String> roles = userMapper.selectRoleCodesByUserId(user.getId());
        List<String> permissions = userMapper.selectPermCodesByUserId(user.getId());
        //封装权限列表（SpringSecurity必需，角色+权限统一封装）
        List<GrantedAuthority> authorities = new ArrayList<>();
        roles.forEach(r -> authorities.add(new SimpleGrantedAuthority(r)));
        permissions.forEach(p -> authorities.add(new SimpleGrantedAuthority(p)));
        //返回SpringSecurity标准用户对象
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(), user.getPassword(), authorities);
    }

}

