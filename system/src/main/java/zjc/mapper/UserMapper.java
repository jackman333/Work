package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.*;
import zjc.entity.DoctorSchedule;
import zjc.entity.PetOwner;
import zjc.entity.User;
import zjc.vo.DoctorSimpleVo;
import zjc.vo.ScheduleListVo;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    @Select("select * from sys_user where username = #{username} and is_deleted = 0")
    User selectByUsername(@Param("username") String username);

    @Select("select r.role_code from sys_user_role ur left join sys_role r on ur.role_id = r.id where ur.user_id = #{userId} and ur.is_deleted = 0 and r.is_deleted = 0")
    List<String> selectRoleCodesByUserId(@Param("userId") Long userId);

    @Select("select p.perm_code from sys_user_role ur " +
            "left join sys_role_permission rp on ur.role_id = rp.role_id " +
            "left join sys_permission p on rp.perm_id = p.id " +
            "where ur.user_id = #{userId} and ur.is_deleted = 0 and rp.is_deleted = 0 and p.is_deleted = 0")
    List<String> selectPermCodesByUserId(@Param("userId") Long userId);

    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("insert into sys_user(username, password, real_name, phone, email, avatar, dept_id, title, status, create_time) values(#{username}, #{password}, #{realName}, #{phone}, #{email}, #{avatar}, #{deptId}, #{title}, #{status}, #{createTime})")
    void save(User user);

    @Select("SELECT * FROM sys_user WHERE id = #{id} AND is_deleted = 0")
    User selectById(@Param("id") Long id);

    Page<User> selectPageList(Page<User> page);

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
            "update_time = NOW()",
            "WHERE id = #{id} AND is_deleted = 0",
            "</script>"
    })
    int updateById(User user);

    @Update("UPDATE sys_user SET is_deleted = 1, update_time = NOW() WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Insert("insert into doctor_schedule(doctor_id, schedule_date, time_slot, max_appointments, booked_count,status,create_time) values(#{doctorId}, #{scheduleDate}, #{timeSlot}, #{maxAppointments}, #{bookedCount},#{status},#{createTime})")
    void addshedule(DoctorSchedule doctorSchedule);

    DoctorSchedule getScheduleList(DoctorSchedule doctorSchedule);

    Page<PetOwner> selectPetOwnerPageList(Page<PetOwner> page);

    @Select("SELECT id FROM sys_role WHERE role_code = #{roleCode} AND is_deleted = 0")
    Long selectRoleIdByCode(@Param("roleCode") String roleCode);

    @Insert("INSERT INTO sys_user_role(user_id, role_id) VALUES(#{userId}, #{roleId})")
    void insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);

    @Select("SELECT u.id, u.real_name " +
            "FROM sys_user u " +
            "INNER JOIN sys_user_role ur ON u.id = ur.user_id " +
            "INNER JOIN sys_role r ON ur.role_id = r.id " +
            "WHERE r.role_code = 'ROLE_DOCTOR' " +
            "AND u.status = 1 " +
            "AND u.is_deleted = 0 " +
            "ORDER BY u.real_name")
    List<DoctorSimpleVo> selectAvailableDoctors();

    @Select("<script>" +
            "SELECT ds.id, ds.doctor_id, u.real_name as doctor_name, ds.schedule_date, " +
            "ds.time_slot, ds.max_appointments, ds.booked_count, ds.status, ds.create_time " +
            "FROM doctor_schedule ds " +
            "LEFT JOIN sys_user u ON ds.doctor_id = u.id " +
            "WHERE 1=1 " +
            "<if test='doctorName != null and doctorName != \"\"'>" +
            "AND u.real_name LIKE CONCAT('%', #{doctorName}, '%') " +
            "</if>" +
            "<if test='scheduleDate != null'>" +
            "AND ds.schedule_date = #{scheduleDate} " +
            "</if>" +
            "ORDER BY ds.schedule_date DESC, ds.time_slot ASC " +
            "</script>")
    Page<ScheduleListVo> selectScheduleList(Page<ScheduleListVo> page, @Param("doctorName") String doctorName, @Param("scheduleDate") LocalDate scheduleDate);

    @Select("SELECT * FROM doctor_schedule WHERE id = #{id}")
    DoctorSchedule selectScheduleById(@Param("id") Long id);

    @Update("<script>" +
            "UPDATE doctor_schedule SET " +
            "<if test='doctorId != null'>doctor_id = #{doctorId},</if>" +
            "<if test='scheduleDate != null'>schedule_date = #{scheduleDate},</if>" +
            "<if test='timeSlot != null'>time_slot = #{timeSlot},</if>" +
            "<if test='maxAppointments != null'>max_appointments = #{maxAppointments},</if>" +
            "<if test='status != null'>status = #{status},</if>" +
            "update_time = NOW() " +
            "WHERE id = #{id}" +
            "</script>")
    int updateSchedule(DoctorSchedule doctorSchedule);

    @Delete("DELETE FROM doctor_schedule WHERE id = #{id}")
    int deleteScheduleById(@Param("id") Long id);
}
