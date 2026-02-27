package zjc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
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
/*
*用户服务实现类
 */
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
    /**
     * 获取宠物所有人列表
     */
    @Override
    public PageResult<PetOwner> ownerlistPage(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<PetOwner> PetOwnerList = UserMapper.selectPetOwnerPageList();
        PageInfo<PetOwner> pageInfo = new PageInfo<>(PetOwnerList);
        return new PageResult<>(
                pageInfo.getTotal(),
                pageInfo.getPages(),
                pageInfo.getList()
        );
    }
    /*
    * 获取用户列表
     */
    @Override
    public PageResult<User> listPage(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<User> userList = UserMapper.selectPageList();
        PageInfo<User> pageInfo = new PageInfo<>(userList);
        return new PageResult<>(
                pageInfo.getTotal(),
                pageInfo.getPages(),
                pageInfo.getList()
        );
    }
    /*
    * 更新用户
     */
    @Override
    public boolean update(User user) {
        if (user == null || user.getId() == null) {
            return false;
        }
        boolean result = UserMapper.updateById(user) > 0;
        //区分修改用户信息和修改登录时间
        if (user.getLastLoginTime()==null) {
            if (result) {
                //根据id清除用户
                clearUserCacheById(user.getId());
            }
        }
        return result;
    }/*
    * 删除用户
     */
    @Override
    public boolean removeById(Long id) {
        if (id == null || id <= 0) {
            return false;
        }
        User user = UserMapper.selectById(id);
        boolean result = UserMapper.deleteById(id) > 0;
        if (result && user != null) {
            //根据id、用户名清除用户
            clearUserCache(user.getId(), user.getUsername());
        }
        return result;
    }
    /*
    * 清除用户缓存
     */
    private void clearUserCacheById(Long userId) {
        User user = UserMapper.selectById(userId);
        if (user != null) {
            clearUserCache(userId, user.getUsername());
        }
    }
    /*
    * 清除用户缓存
     */
    private void clearUserCache(Long userId, String username) {
        cacheService.delete(USER_CACHE_PREFIX + "info:" + username);
        cacheService.delete(USER_CACHE_PREFIX + "roles:" + userId);
        cacheService.delete(USER_CACHE_PREFIX + "perms:" + userId);
    }
}
