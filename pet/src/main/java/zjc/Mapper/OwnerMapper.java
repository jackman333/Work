package zjc.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;
import zjc.entity.AppointmentVo;
import zjc.entity.Pet;
import zjc.entity.PetOwner;

import java.util.List;

/**
* @author jack'man
* @description 针对表【pet(宠物档案表)】的数据库操作Mapper
* @createDate 2026-02-05 15:39:47
* @Entity zjc.entity.Pet
*/
@Mapper
public interface OwnerMapper extends BaseMapper<PetOwner> {

    /**
     * 根据ID查询单条宠物主人信息（过滤逻辑删除数据）
     */
    @Select("SELECT * FROM pet_owner WHERE id = #{id} AND is_deleted = 0")
    PetOwner selectById(@Param("id") Long id);

    @Select("SELECT * FROM pet WHERE owner_id = #{userId} ORDER BY create_time DESC")
    List<Pet> selectPageList(Long userId);

    /**
     * 修改宠物主人信息（动态更新，只更新非空字段）
     */
    @Update({
            "<script>",
            "UPDATE pet_owner SET ",
            "<if test='username != null'>username = #{username},</if>",
            "<if test='password != null'>password = #{password},</if>",
            "<if test='realName != null'>real_name = #{realName},</if>",
            "<if test='phone != null'>phone = #{phone},</if>",
            "<if test='email != null'>email = #{email},</if>",
            "<if test='avatar != null'>avatar = #{avatar},</if>",
            "<if test='address != null'>address = #{address},</if>",
            "<if test='emergencyContact != null'>emergency_contact = #{emergencyContact},</if>",
            "<if test='emergencyPhone != null'>emergency_phone = #{emergencyPhone},</if>",
            "<if test='memberlevel != null'>memberlevel = #{memberlevel},</if>",
            "<if test='status != 0'>status = #{status},</if>", // int类型不能用null判断，判断是否非0
            "<if test='lastLoginTime != null'>last_login_time = #{lastLoginTime},</if>",
            "<if test='registerTime != null'>register_time = #{registerTime},</if>",
            "update_time = NOW() ", // 每次修改自动更新时间
            "WHERE id = #{id} AND is_deleted = 0",
            "</script>"
    })
    int updateById(PetOwner petOwner);
    @Select("SELECT appointment_no,appointment_date,a.status,p.pet_name,s.real_name,a.time_slot FROM appointment a " +
            "LEFT JOIN pet p on a.pet_id=p.id " +
            "LEFT JOIN sys_user s on a.doctor_id=s.id " +
            "WHERE a.owner_id = #{userId}")
    List<AppointmentVo> getAppointments(Long userId);
    @Select("SELECT COUNT(*) FROM appointment WHERE owner_id = #{userId} AND status = 'CONFIRMED'")
    Long getWaitingAppointments(Long userId);
    @Select("SELECT COUNT(*) FROM appointment WHERE owner_id = #{userid} AND status = 'COMPLETED'")
    Long getFinishedAppointments(Long userid);
}




