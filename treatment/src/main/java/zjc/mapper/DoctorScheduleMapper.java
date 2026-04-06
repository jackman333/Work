package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import zjc.entity.DoctorSchedule;

/**
* @author jack'man
* @description 针对表【doctor_schedule(医生排班表)】的数据库操作Mapper
*/
public interface DoctorScheduleMapper extends BaseMapper<DoctorSchedule> {

    @Select("select status from doctor_schedule where doctor_id = #{doctorId} " +
            "AND id = #{scheduleId} AND booked_count < max_appointments FOR UPDATE")
    String selectStatusForUpdate(Long doctorId, Long scheduleId);

    @Update("update doctor_schedule set booked_count = booked_count + 1 " +
            "where id = #{scheduleId} AND booked_count < max_appointments")
    int updateBookedCount(Long scheduleId);

    @Update("update doctor_schedule set booked_count = booked_count - 1 " +
            "where id = #{scheduleId} AND booked_count > 0")
    int decreaseBookedCount(Long scheduleId);
}
