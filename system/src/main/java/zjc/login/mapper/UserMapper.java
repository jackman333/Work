package zjc.login.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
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

    // 添加默认角色
    @Select("insert into sys_user_role(user_id, role_id) values(#{userId}, #{roleId})")
    void AddDefaultRole(Long userId, int roleId);
}
