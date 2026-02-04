package zjc.login.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.stereotype.Service;
import zjc.entity.User;

import java.util.List;

public interface UserService extends IService<User> {
    // 根据用户名查询用户
    User getByUsername(String username);

    // 根据用户ID查询角色编码
    List<String> getRoleCodesByUserId(Long userId);

    // 根据用户ID查询权限编码
    List<String> getPermCodesByUserId(Long userId);


    void AddDefaultRole(Long id, int i);
}
