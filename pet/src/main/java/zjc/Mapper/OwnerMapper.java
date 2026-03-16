package zjc.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.*;
import zjc.entity.AppointmentVo;
import zjc.entity.Pet;
import zjc.entity.PetOwner;

import java.util.List;

@Mapper
public interface OwnerMapper extends BaseMapper<PetOwner> {

    @Select("SELECT * FROM pet_owner WHERE id = #{id} AND is_deleted = 0")
    PetOwner selectById(@Param("id") Long id);

    Page<Pet> selectPageList(Page<Pet> page, @Param("userId") Long userId);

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
            "<if test='status != 0'>status = #{status},</if>",
            "<if test='lastLoginTime != null'>last_login_time = #{lastLoginTime},</if>",
            "<if test='registerTime != null'>register_time = #{registerTime},</if>",
            "update_time = NOW() ",
            "WHERE id = #{id} AND is_deleted = 0",
            "</script>"
    })
    int updateById(PetOwner petOwner);

    Page<AppointmentVo> getAppointments(Page<AppointmentVo> page, @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM appointment WHERE owner_id = #{userId} AND status = 'CONFIRMED'")
    Long getWaitingAppointments(Long userId);

    @Select("SELECT COUNT(*) FROM appointment WHERE owner_id = #{userid} AND status = 'COMPLETED'")
    Long getFinishedAppointments(Long userid);
}




