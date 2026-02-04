package zjc.login.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import zjc.entity.User;
import zjc.login.mapper.UserMapper;
import zjc.login.service.UserService;

import java.util.List;
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    private UserMapper UserMapper;
    @Override
    public User getByUsername(String username) {
        return UserMapper.selectByUsername(username);
    }

    @Override
    public List<String> getRoleCodesByUserId(Long userId) {
        return UserMapper.selectRoleCodesByUserId(userId);
    }

    @Override
    public List<String> getPermCodesByUserId(Long userId) {
        return UserMapper.selectPermCodesByUserId(userId);
    }
    @Override
    public void AddDefaultRole(Long userId, int roleId) {
        UserMapper.AddDefaultRole(userId, roleId);
    }
}
