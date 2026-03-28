package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import zjc.entity.Inventory;
import zjc.entity.Medicine;

import java.util.List;
import java.util.Map;

@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {

    @Select("SELECT * FROM inventory " +
            "WHERE medicine_id = #{medicineId} " +
            "AND status = 'NORMAL' " +
            "AND quantity > 0 " +
            "AND expiry_date > CURDATE() " +
            "ORDER BY expiry_date ASC, create_time ASC " +
            "FOR UPDATE")
    List<Inventory> selectAvailableBatches(@Param("medicineId") Long medicineId);

    @Update("UPDATE inventory SET " +
            "quantity = quantity - #{deductQuantity}, " +
            "status = CASE WHEN quantity - #{deductQuantity} <= 0 THEN 'EMPTY' ELSE status END, " +
            "update_time = NOW() " +
            "WHERE id = #{inventoryId} " +
            "AND quantity >= #{deductQuantity} ")
    int deductStock(@Param("inventoryId") Long inventoryId,
                    @Param("deductQuantity") Integer deductQuantity);

    @Select("SELECT medicine_name,specification FROM medicine WHERE id = #{medicineId}")
    Medicine getById(Long medicineId);

    @Select("SELECT id FROM medicine WHERE medicine_code = #{medicineCode}")
    Long selectMedicineIdByCode(@Param("medicineCode") String medicineCode);

    @Select("SELECT * FROM inventory WHERE medicine_id = #{medicineId} AND batch_no = #{batchNo} LIMIT 1")
    Inventory selectByMedicineAndBatch(@Param("medicineId") Long medicineId, @Param("batchNo") String batchNo);

    @Select("SELECT m.id as medicine_id, m.medicine_name, m.warning_threshold," +
            "COALESCE(SUM(i.quantity), 0) as total_quantity " +
            "FROM medicine m " +
            "LEFT JOIN inventory i ON m.id = i.medicine_id AND i.status = 'NORMAL' " +
            "GROUP BY m.id, m.medicine_name, m.warning_threshold")
    List<Map<String, Object>> selectStockSummary();

    @Select("SELECT * FROM inventory " +
            "WHERE status = 'NORMAL' " +
            "AND expiry_date < CURDATE() " +
            "AND quantity > 0")
    List<Inventory> selectExpiredBatches();

    @Update("UPDATE inventory SET status = 'EXPIRED', update_time = NOW() WHERE id = #{id}")
    int updateStatusToExpired(@Param("id") Long id);

    @Select("SELECT DISTINCT m.id as medicine_id, m.medicine_name " +
            "FROM medicine m " +
            "INNER JOIN inventory i ON m.id = i.medicine_id " +
            "WHERE i.status = 'NORMAL' " +
            "AND i.quantity > 0 " +
            "AND i.expiry_date > CURDATE() " +
            "ORDER BY m.medicine_name ASC")
    List<Map<String, Object>> selectAvailableMedicines();
}
