package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;
import zjc.entity.DoctorSchedule;
import zjc.entity.PetOwner;
import zjc.entity.User;

import java.util.List;
@Mapper
/**
 * 用户Mapper
 */
public interface UserMapper extends BaseMapper<User> {
    // 根据用户名查询用户（排除已删除）
    @Select("select * from sys_user where username = #{username} and is_deleted = 0")
    User selectByUsername(@Param("username") String username);

    // 根据用户ID查询角色编码
    @Select("select r.role_code from sys_user_role ur left join sys_role r on ur.role_id = r.id where ur.user_id = #{userId} and ur.is_deleted = 0 and r.is_deleted = 0")
    List<String> selectRoleCodesByUserId(@Param("userId") Long userId);

    // 根据用户ID查询权限编码
    @Select("select p.perm_code from sys_user_role ur " +
            "left join sys_role_permission rp on ur.role_id = rp.role_id " +
            "left join sys_permission p on rp.perm_id = p.id " +
            "where ur.user_id = #{userId} and ur.is_deleted = 0 and rp.is_deleted = 0 and p.is_deleted = 0")
    List<String> selectPermCodesByUserId(@Param("userId") Long userId);

    // 添加用户
    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("insert into sys_user(username, password, real_name, phone, email, avatar, dept_id, title, status, create_time) values(#{username}, #{password}, #{realName}, #{phone}, #{email}, #{avatar}, #{deptId}, #{title}, #{status}, #{createTime})")
    void save(User user);
//    // 添加角色
//    @Select("insert into sys_user_role(user_id, role_id) values(#{userId}, #{roleId})")
//    void AddRole(Long userId, int roleId);




    /**
     * 根据ID查询单条用户信息（排除逻辑删除的数据）
     */
    @Select("SELECT * FROM sys_user WHERE id = #{id} AND is_deleted = 0")
    User selectById(@Param("id") Long id);

    /**
     * 分页查询用户列表（排除逻辑删除的数据）
     * 注：分页由PageHelper插件实现，这里只写基础查询SQL
     */
    @Select("SELECT * FROM sys_user WHERE is_deleted = 0 ORDER BY create_time DESC")
    List<User> selectPageList();

    /**
     * 修改用户信息（动态更新，只更新非空字段）
     */
    @Update({
            "<script>",
            "UPDATE sys_user SET",
            "<if test='username != null'>username = #{username},</if>",
            "<if test='password != null'>password = #{password},</if>",
            "<if test='realName != null'>real_name = #{realName},</if>",
            "<if test='phone != null'>phone = #{phone},</if>",
            "<if test='email != null'>email = #{email},</if>",
            "<if test='avatar != null'>avatar = #{avatar},</if>",
            "<if test='deptId != null'>dept_id = #{deptId},</if>",
            "<if test='title != null'>title = #{title},</if>",
            "<if test='status != null'>status = #{status},</if>",
            "<if test='lastLoginTime != null'>last_login_time = #{lastLoginTime},</if>",
            "update_time = NOW()", // 每次修改更新时间
            "WHERE id = #{id} AND is_deleted = 0",
            "</script>"
    })
    int updateById(User user);

    /**
     * 逻辑删除用户（修改is_deleted为1）
     */
    @Update("UPDATE sys_user SET is_deleted = 1, update_time = NOW() WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
    /*
    新增排班
     */
    @Insert("insert into doctor_schedule(doctor_id, schedule_date, time_slot, max_appointments, booked_count,status,create_time) values(#{doctorId}, #{scheduleDate}, #{timeSlot}, #{maxAppointments}, #{bookedCount},#{status},#{createTime})")
    void addshedule(DoctorSchedule doctorSchedule);

    DoctorSchedule getScheduleList(DoctorSchedule doctorSchedule);

    List<PetOwner> selectPetOwnerPageList();
}
