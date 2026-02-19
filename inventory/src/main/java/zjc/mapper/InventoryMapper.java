package zjc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import zjc.entity.Inventory;
import zjc.entity.Medicine;

import java.util.List;

@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {

    /**
     * 查询可用库存批次（按先进先出：先按有效期排序，再按入库时间排序）
     * 使用FOR UPDATE锁定行，防止并发问题
     */
    @Select("SELECT * FROM inventory " +
            "WHERE medicine_id = #{medicineId} " +
            "AND status = 'NORMAL' " +
            "AND quantity > 0 " +
            "AND expiry_date > CURDATE() " +
            "ORDER BY expiry_date ASC, create_time ASC " +
            "FOR UPDATE")
    List<Inventory> selectAvailableBatches(@Param("medicineId") Long medicineId);

    /**
     * 乐观锁更新库存
     */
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
    @Select("SELECT * FROM inventory WHERE medicine_id = #{medicineId} AND batch_no = #{batchNo} LIMIT 1")
    Inventory selectByMedicineAndBatch(@Param("medicineId") Long medicineId, @Param("batchNo") String batchNo);
}
