package zjc.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import zjc.Dto.UserAddDTO;
import zjc.Vo.PageResult;
import zjc.entity.DoctorSchedule;
import zjc.entity.PetOwner;
import zjc.entity.User;
import zjc.exception.BusinessException;
import zjc.mapper.UserMapper;
import zjc.result.Result;
import zjc.service.CacheService;
import zjc.service.UserService;
import zjc.vo.DoctorSimpleVo;
import zjc.vo.ScheduleListVo;

import java.time.LocalDate;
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
                throw new BusinessException(400,"医生不存在");
            }
            if (doctor.getStatus() == 0) {
                throw new BusinessException(400,"医生状态异常");
            }
            DoctorSchedule oldDoctorSchedule = UserMapper.getScheduleList(doctorSchedule);
            if (oldDoctorSchedule != null) {
                throw new BusinessException(400,"该医生在所选日期和时段已有排班，请检查后重试");
            }
            doctorSchedule.setBookedCount(0);
            doctorSchedule.setCreateTime(LocalDateTime.now());
            doctorSchedule.setStatus("AVAILABLE");
            UserMapper.addshedule(doctorSchedule);
            return Result.success("插入排班成功");
        } catch (Exception e) {
            log.error("添加排班失败", e);
            throw new BusinessException(500, "添加排班失败，请稍后重试");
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
    @Transactional
    public void addWithRole(UserAddDTO dto) {
        User user = new User();
        BeanUtils.copyProperties(dto, user);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setIs_deleted(0);
        UserMapper.save(user);
        //添加角色
        if (StringUtils.hasText(dto.getRoleType())) {
            String roleCode = "ROLE_" + dto.getRoleType().toUpperCase();
            Long roleId = UserMapper.selectRoleIdByCode(roleCode);
            if (roleId == null) {
                throw new BusinessException(400, "角色不存在: " + roleCode);
            }
            UserMapper.insertUserRole(user.getId(), roleId);
        }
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
        boolean passwordChanged = false;
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            if (!user.getPassword().startsWith("$2a$") && !user.getPassword().startsWith("$2b$")) {
                user.setPassword(passwordEncoder.encode(user.getPassword()));
                passwordChanged = true;
            }
        } else {
            user.setPassword(null);
        }
        boolean result = UserMapper.updateById(user) > 0;
        if (result) {
            if (passwordChanged) {
                clearUserCacheById(user.getId());
            } else if (user.getLastLoginTime() == null) {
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

    @Override
    public List<DoctorSimpleVo> getAvailableDoctors() {
        return UserMapper.selectAvailableDoctors();
    }

    @Override
    public PageResult<ScheduleListVo> getScheduleList(String doctorName, LocalDate scheduleDate, Integer pageNum, Integer pageSize) {
        Page<ScheduleListVo> page = new Page<>(pageNum, pageSize);
        Page<ScheduleListVo> result = UserMapper.selectScheduleList(page, doctorName, scheduleDate);
        return new PageResult<>(
                result.getTotal(),
                (int) result.getPages(),
                result.getRecords());
    }

    @Override
    public Result updateSchedule(DoctorSchedule doctorSchedule) {
        if (doctorSchedule == null || doctorSchedule.getId() == null) {
            return Result.fail("排班ID不能为空");
        }
        DoctorSchedule existing = UserMapper.selectScheduleById(doctorSchedule.getId());
        if (existing == null) {
            return Result.fail("排班记录不存在");
        }
        if (existing.getBookedCount() > 0) {
            return Result.fail("该排班已有预约，无法修改");
        }
        if (doctorSchedule.getDoctorId() != null) {
            User doctor = UserMapper.selectById(doctorSchedule.getDoctorId());
            if (doctor == null || doctor.getStatus() == 0) {
                return Result.fail("医生不存在或状态异常");
            }
        }
        int result = UserMapper.updateSchedule(doctorSchedule);
        if (result > 0) {
            return Result.success("修改排班成功");
        }
        return Result.fail("修改排班失败");
    }

    @Override
    public Result deleteSchedule(Long id) {
        if (id == null || id <= 0) {
            return Result.fail("排班ID无效");
        }
        DoctorSchedule existing = UserMapper.selectScheduleById(id);
        if (existing == null) {
            return Result.fail("排班记录不存在");
        }
        if (existing.getBookedCount() > 0) {
            return Result.fail("该排班已有预约，无法删除");
        }
        int result = UserMapper.deleteScheduleById(id);
        if (result > 0) {
            return Result.success("删除排班成功");
        }
        return Result.fail("删除排班失败");
    }
}
