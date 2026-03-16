package zjc.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import zjc.Vo.PageResult;
import zjc.entity.DoctorSchedule;
import zjc.entity.PetOwner;
import zjc.entity.User;
import zjc.mapper.UserMapper;
import zjc.result.Result;
import zjc.service.CacheService;
import zjc.service.UserService;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private UserMapper UserMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CacheService cacheService;

    private static final String USER_CACHE_PREFIX = "user:";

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
    public Result addshedule(DoctorSchedule doctorSchedule) {
        try {
            User doctor = UserMapper.selectById(doctorSchedule.getDoctorId());
            if (doctor == null) {
                throw new RuntimeException("医生不存在");
            }
            if (doctor.getStatus() == 0) {
                throw new RuntimeException("医生状态异常");
            }
            DoctorSchedule oldDoctorSchedule = UserMapper.getScheduleList(doctorSchedule);
            if (oldDoctorSchedule != null) {
                throw new RuntimeException("该医生在所选日期和时段已有排班，请检查后重试");
            }
            doctorSchedule.setBookedCount(0);
            doctorSchedule.setCreateTime(LocalDateTime.now());
            doctorSchedule.setStatus(1);
            UserMapper.addshedule(doctorSchedule);
            return Result.success("插入排班成功");
        } catch (Exception e) {
            throw new RuntimeException("添加排班失败: " + e.getMessage());
        }
    }

    @Override
    public void add(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setIs_deleted(0);
        UserMapper.save(user);
    }

    @Override
    public User getById(Long id) {
        if (id == null || id <= 0) {
            return null;
        }
        return UserMapper.selectById(id);
    }

    @Override
    public PageResult<PetOwner> ownerlistPage(Integer pageNum, Integer pageSize) {
        Page<PetOwner> page = new Page<>(pageNum, pageSize);
        Page<PetOwner> result = UserMapper.selectPetOwnerPageList(page);
        return new PageResult<>(
                result.getTotal(),
                (int) result.getPages(),
                result.getRecords()
        );
    }

    @Override
    public PageResult<User> listPage(Integer pageNum, Integer pageSize) {
        Page<User> page = new Page<>(pageNum, pageSize);
        Page<User> result = UserMapper.selectPageList(page);
        return new PageResult<>(
                result.getTotal(),
                (int) result.getPages(),
                result.getRecords()
        );
    }

    @Override
    public boolean update(User user) {
        if (user == null || user.getId() == null) {
            return false;
        }
        boolean result = UserMapper.updateById(user) > 0;
        if (user.getLastLoginTime()==null) {
            if (result) {
                clearUserCacheById(user.getId());
            }
        }
        return result;
    }

    @Override
    public boolean removeById(Long id) {
        if (id == null || id <= 0) {
            return false;
        }
        User user = UserMapper.selectById(id);
        boolean result = UserMapper.deleteById(id) > 0;
        if (result && user != null) {
            clearUserCache(user.getId(), user.getUsername());
        }
        return result;
    }

    private void clearUserCacheById(Long userId) {
        User user = UserMapper.selectById(userId);
        if (user != null) {
            clearUserCache(userId, user.getUsername());
        }
    }

    private void clearUserCache(Long userId, String username) {
        cacheService.delete(USER_CACHE_PREFIX + "info:" + username);
        cacheService.delete(USER_CACHE_PREFIX + "roles:" + userId);
        cacheService.delete(USER_CACHE_PREFIX + "perms:" + userId);
    }
}
