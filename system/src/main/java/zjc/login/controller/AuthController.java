package zjc.login.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import zjc.Vo.LoginVo;
import zjc.Vo.RegisterVo;
import zjc.entity.User;
import zjc.enums.ResultCodeEnum;
import zjc.exception.BusinessException;
import zjc.login.service.UserService;
import zjc.result.Result;
import zjc.utils.JwtUtil;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserService userService;
    @Autowired
    private PasswordEncoder passwordEncoder;
    /*
    注册接口
     */
    @PostMapping("/register")
    public Result<Map<String, String>> register(@RequestBody RegisterVo registerVo) {
        // 1. 简单校验
        if (!StringUtils.hasText(registerVo.getUsername()) || !StringUtils.hasText(registerVo.getPassword())) {
            throw new BusinessException(ResultCodeEnum.USERNAME_PASSWORD_ERROR);
        }

        // 2. 查重：用户名已存在？
        if (userService.getByUsername(registerVo.getUsername()) != null) {
            throw new BusinessException(ResultCodeEnum.USERNAME_EXIST);
        }

        // 3. 构建用户实体
        User user = new User();
        user.setUsername(registerVo.getUsername());
        user.setPassword(passwordEncoder.encode(registerVo.getPassword())); // BCrypt加密
        user.setRealName(registerVo.getRealName());
        user.setPhone(registerVo.getPhone());
        user.setEmail(registerVo.getEmail());
        user.setAvatar(registerVo.getAvatar());
        user.setDeptId(registerVo.getDeptId());
        user.setTitle(registerVo.getTitle());
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setIs_deleted(0);


        // 4. 保存用户
        userService.save(user);

        // 5. 自动赋予默认角色-----
        // 需要在SysUserRoleMapper新增：insert(UserId, RoleId)
        userService.AddDefaultRole(user.getId(),3);

        // 6. 注册即登录：生成token返回
        String token = jwtUtil.generateToken(user.getUsername());
        Map<String, String> result = new HashMap<>();
        result.put("token", token);
        return Result.success(result);
    }
    /**
     * 登录接口：核心流程→认证→生成token→返回
     */
    @PostMapping("/login")
    public Result<Map<String, String>> login(@RequestBody LoginVo loginForm) {
        // 1. 用户名密码认证
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginForm.getUsername(), loginForm.getPassword())
        );
        // 2. 认证成功，生成token
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtUtil.generateToken(userDetails.getUsername());
        // 3. 返回token
        Map<String, String> result = new HashMap<>();
        result.put("token", token);
        return Result.success(result);
    }

    /**
     * 退出登录：前后端分离只需前端删除token，后端无需处理
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }
}
