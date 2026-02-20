package zjc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import zjc.Vo.PageResult;
import zjc.entity.DoctorSchedule;
import zjc.entity.PetOwner;
import zjc.entity.User;
import zjc.result.Result;

import java.util.List;

public interface UserService extends IService<User> {
    // 根据用户名查询用户
    User getByUsername(String username);

    // 根据用户ID查询角色编码
    List<String> getRoleCodesByUserId(Long userId);

    // 根据用户ID查询权限编码
    List<String> getPermCodesByUserId(Long userId);

//    void  insert(RegisterDto registerDto);


    /**
     * 新增用户
     */
    void add(User user);

    /**
     * 根据ID查询单条用户信息
     */
    User getById(Long id);

    /**
     * 分页查询用户列表
     * @param pageNum 当前页码
     * @param pageSize 每页条数
     */
    PageResult<User> listPage(Integer pageNum, Integer pageSize);

    /**
     * 修改用户信息
     */
    boolean update(User user);

    /**
     * 删除用户（逻辑删除）
     */
    boolean removeById(Long id);
    /*
    添加排班
     */
    Result addshedule(DoctorSchedule doctorSchedule);

    PageResult<PetOwner> ownerlistPage(Integer pageNum, Integer pageSize);
}
