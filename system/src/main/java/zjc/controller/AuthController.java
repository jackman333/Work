package zjc.controller;

import com.google.gson.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import zjc.Dto.LoginDto;
import zjc.annotation.Log;
import zjc.service.OwnerService;
import zjc.service.OwnerUserDetailsService;
import zjc.service.UserService;
import zjc.Dto.PetOwnerDto;
import zjc.entity.PetOwner;
import zjc.entity.User;
import zjc.result.Result;
import zjc.utils.JwtUtil;
import zjc.utils.SecurityContextUtil;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private UserDetailsService  userDetailsService;
    @Autowired
    private OwnerUserDetailsService ownerUserDetailsService;
    @Autowired
    private UserService userService;
    @Autowired
    private OwnerService ownerService;
    @Autowired
    private PasswordEncoder encoder;
    @Autowired
    private JwtUtil jwtUtil;

    // 员工登录
    @Log(operation = "员工登录")
    @PostMapping("/user/login")
    public Result<Map<String, Object>> UserLogin(@RequestBody LoginDto dto) throws JSONException {
        UserDetails user = userDetailsService.loadUserByUsername(dto.getUsername());
        if (!encoder.matches(dto.getPassword(), user.getPassword())) {
            return Result.fail("密码错误");
        }

        //完整存储用户角色和权限
        List<String> roles = new ArrayList<>();
        List<String> permissions = new ArrayList<>();
        user.getAuthorities().forEach(auth -> {
            String authStr = auth.getAuthority();
            if (authStr.startsWith("ROLE_")) {
                roles.add(authStr);
            } else {
                permissions.add(authStr);
            }
        });

        User user1 = userService.getByUsername(dto.getUsername());
        if (user1 == null)
        {
            return Result.fail("用户不存在");
        }
        //更新最近登录时间
        user1.setLastLoginTime(LocalDateTime.now());
        userService.update(user1);
        String token = jwtUtil.createUserToken(user1.getId(), user1.getUsername(), roles, permissions);
        //返回用户角色类型和token
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("type", roles.get(0));
        return Result.success(result);
    }
    // 主人登录
    @Log(operation = "宠物主人登录")
    @PostMapping("/owner/login")
    public Result<Map<String, Object>> ownerLogin(@RequestBody PetOwnerDto dto) {
        UserDetails ownerdetails = ownerUserDetailsService.loadUserByUsername(dto.getUsername());
        if (!encoder.matches(dto.getPassword(), ownerdetails.getPassword())) {
            return Result.fail("密码错误");
        }
        PetOwner owner = ownerService.getByUsername(dto.getUsername());
        if (owner == null)
        {
            return Result.fail("用户不存在");
        }
        //更新最近登录时间
        ownerService.updatelastLoginTime(owner);
        String token = jwtUtil.createOwnerToken(owner.getId(), owner.getUsername());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        //获取主人角色
        List<String> roles = new ArrayList<>();
        ownerdetails.getAuthorities().forEach(auth -> {
            String authStr = auth.getAuthority();
            if (authStr.startsWith("ROLE_")) {
                roles.add(authStr);
            }
        });
        result.put("type",roles.get(0));
        return Result.success(result);
    }
    // 主人注册
    @PostMapping("/owner/register")
    public Result<Void> ownerregister(@RequestBody PetOwnerDto dto) {
        ownerService.register(dto);
        return Result.success();
    }
}
