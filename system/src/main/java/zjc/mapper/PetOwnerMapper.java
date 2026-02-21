package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;
import zjc.entity.PetOwner;

import java.util.List;

@Mapper
/**
 * 用户Mapper
 */
public interface PetOwnerMapper extends BaseMapper<PetOwner> {
    // 根据用户名查询用户（排除已删除）
    @Select("select * from Pet_Owner where username = #{username} and is_deleted = 0")
    PetOwner selectByUsername(@Param("username") String username);
    // 根据用户ID查询角色编码
    @Select("select r.role_code from sys_user_role ur left join sys_role r on ur.role_id = r.id where ur.user_id = #{userId} and ur.is_deleted = 0 and r.is_deleted = 0")
    List<String> selectRoleCodesByUserId(@Param("userId") Long userId);

    // 根据用户ID查询权限编码
    @Select("select p.perm_code from sys_user_role ur " +
            "left join sys_role_permission rp on ur.role_id = rp.role_id " +
            "left join sys_permission p on rp.perm_id = p.id " +
            "where ur.user_id = #{userId} and ur.is_deleted = 0 and rp.is_deleted = 0 and p.is_deleted = 0")
    List<String> selectPermCodesByUserId(@Param("userId") Long userId);
    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("insert into Pet_Owner(username, password, real_name, phone, email, avatar, address, emergency_contact, emergency_phone,member_level,status,last_login_time,register_time,create_time,update_time,is_deleted) values(#{username}, #{password}, #{realName}, #{phone}, #{email}, #{avatar}, #{address}, #{emergencyContact}, #{emergencyPhone},#{memberlevel},#{status},#{lastLoginTime},#{registerTime},#{createTime},#{updateTime},#{is_deleted})")
    void save(PetOwner petOwner);
    // 添加默认角色
    @Insert("insert into sys_user_role(user_id, role_id) values(#{userId}, #{roleId})")
    void AddRole(Long userId, int roleId);
    @Update("update Pet_Owner set member_level=#{memberlevel}")
    void updatebyid(Long ownerId,String memberlevel);
}
