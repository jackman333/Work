package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import zjc.entity.InventoryAlert;

import java.util.List;
import java.util.Map;

@Mapper
public interface InventoryAlertMapper extends BaseMapper<InventoryAlert> {

    @Select("SELECT alert_type, COUNT(*) as count FROM inventory_alert " +
            "WHERE status = 'PENDING' GROUP BY alert_type")
    List<Map<String, Object>> countByAlertType();

    @Update("UPDATE inventory_alert SET status = 'RESOLVED', handle_remark = #{remark}, " +
            "update_time = NOW() WHERE id = #{id}")
    int resolveAlert(@Param("id") Long id, @Param("remark") String remark);

    @Select("SELECT COUNT(*) FROM inventory_alert WHERE medicine_id = #{medicineId} " +
            "AND alert_type = #{alertType} AND status = 'PENDING'")
    int countPendingAlert(@Param("medicineId") Long medicineId, @Param("alertType") String alertType);
}
