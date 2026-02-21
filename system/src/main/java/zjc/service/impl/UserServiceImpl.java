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
import zjc.service.UserService;

import java.time.LocalDateTime;
import java.util.List;
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    private UserMapper UserMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;

    /*
    admin接口
     */

    // 根据用户名查询用户
    @Override
    public User getByUsername(String username) {
        return UserMapper.selectByUsername(username);
    }
    // 根据用户ID查询角色编码
    @Override
    public List<String> getRoleCodesByUserId(Long userId) {
        return UserMapper.selectRoleCodesByUserId(userId);
    }
    // 根据用户ID查询权限编码
    @Override
    public List<String> getPermCodesByUserId(Long userId) {
        return UserMapper.selectPermCodesByUserId(userId);
    }

    @Override
    public Result addshedule(DoctorSchedule doctorSchedule) {
        try {
            //查询医生状态是否正常
            User doctor = UserMapper.selectById(doctorSchedule.getDoctorId());
            if (doctor == null) {
                throw new RuntimeException("医生不存在");
            }
            if (doctor.getStatus()==0)
            {
                throw new RuntimeException("医生状态异常");
            }
            //查询该医生在同一日期和时段是否已有排班
            DoctorSchedule oldDoctorSchedule = UserMapper.getScheduleList(doctorSchedule);
            if (oldDoctorSchedule != null) {
                throw new RuntimeException("该医生在所选日期和时段已有排班，请检查后重试");
            }
            // 插入排班
            doctorSchedule.setBookedCount(0);
            doctorSchedule.setCreateTime(LocalDateTime.now());
            doctorSchedule.setStatus(1);
            UserMapper.addshedule(doctorSchedule);
            return Result.success("插入排班成功");
        }catch (Exception e)
        {
            throw new RuntimeException("添加排班失败: "+e.getMessage());
        }
    }

    // 注册
//    @Override
//    public void insert(RegisterDto registerDto)
//    {
//        User user = new User();
//        BeanUtils.copyProperties(registerDto, user);
//        user.setPassword(passwordEncoder.encode(registerDto.getPassword()));
//        user.setStatus(1);
//        user.setCreateTime(LocalDateTime.now());
//        user.setIs_deleted(0);
//
//
//        //保存用户
//        UserMapper.save(user);
//    }


    /*
    * 以下为用户管理相关
     */
    @Override
    public void add(User user){
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setIs_deleted(0);


        //保存用户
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
        // 1. 设置分页参数（PageHelper插件核心）
        PageHelper.startPage(pageNum, pageSize);
        // 2. 查询数据（自动分页）
        List<PetOwner> PetOwnerList = UserMapper.selectPetOwnerPageList();
        // 3. 封装分页信息
        PageInfo<PetOwner> pageInfo = new PageInfo<>(PetOwnerList);
        // 4. 构造分页结果返回
        return new PageResult<>(
                pageInfo.getTotal(), // 总条数
                pageInfo.getPages(), // 总页数
                pageInfo.getList()   // 当前页数据
        );
    }

    @Override
    public PageResult<User> listPage(Integer pageNum, Integer pageSize) {
        // 1. 设置分页参数（PageHelper插件核心）
        PageHelper.startPage(pageNum, pageSize);
        // 2. 查询数据（自动分页）
        List<User> userList = UserMapper.selectPageList();
        // 3. 封装分页信息
        PageInfo<User> pageInfo = new PageInfo<>(userList);
        // 4. 构造分页结果返回
        return new PageResult<>(
                pageInfo.getTotal(), // 总条数
                pageInfo.getPages(), // 总页数
                pageInfo.getList()   // 当前页数据
        );
    }

    @Override
    public boolean update(User user) {
        if (user == null || user.getId() == null) {
            return false;
        }
        // 调用Mapper修改，返回受影响行数>0则成功
        return UserMapper.updateById(user) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        if (id == null || id <= 0) {
            return false;
        }
        // 调用Mapper逻辑删除，返回受影响行数>0则成功
        return UserMapper.deleteById(id) > 0;
    }
}
