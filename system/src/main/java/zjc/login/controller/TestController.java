package zjc.login.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import zjc.result.Result;

@RestController
@RequestMapping("/test")
public class TestController {
    // 1. 匿名访问：无需登录（测试跨域+基础接口）
    @GetMapping("/anon")
    public Result<String> anon() {
        return Result.success("匿名访问成功（无需登录）");
    }

    // 2. 认证访问：只需登录，无权限要求（测试JWT认证）
    @GetMapping("/auth")
    public Result<String> auth() {
        return Result.success("认证访问成功（已登录，无权限要求）");
    }

    // 3. 角色校验：仅管理员角色可访问（ROLE_ADMIN）
    @GetMapping("/role/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> adminRole() {
        return Result.success("管理员角色访问成功（需要ROLE_ADMIN）");
    }

    // 4. 权限校验：仅拥有sys:user:list权限可访问（管理员专属）
    @GetMapping("/perm/user/list")
    @PreAuthorize("hasAuthority('sys:user:list')")
    public Result<String> userListPerm() {
        return Result.success("权限访问成功（需要sys:user:list）");
    }

    // 5. 权限校验：普通用户可访问（sys:info:query）
    @GetMapping("/perm/info/query")
    @PreAuthorize("hasAuthority('sys:info:query')")
    public Result<String> infoQueryPerm() {
        return Result.success("权限访问成功（需要sys:info:query）");
    }
}
