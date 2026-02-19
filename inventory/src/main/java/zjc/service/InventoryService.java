package zjc.service;

import zjc.dto.InventoryDeductDTO;
import zjc.entity.Medicine;

import java.util.List;

/**
 * 库存服务接口
 */
public interface InventoryService {

    /**
     * 入库批次
     */
    zjc.result.Result<Long> inbound(zjc.dto.InventoryInboundDTO dto);
    /**
     * 扣减库存（先进先出策略）
     * @param medicineId 药品ID
     * @param requiredQuantity 需要数量
     * @param relatedId 关联业务ID
     * @param relatedType 关联业务类型
     * @param operatorId 操作人ID
     * @return 扣减明细列表
     */
    List<InventoryDeductDTO> deductInventory(Long medicineId, Integer requiredQuantity,
                                             Long relatedId, String relatedType, Long operatorId);

    /**
     * 检查库存是否充足
     * @param medicineId 药品ID
     * @param requiredQuantity 需要数量
     * @return 是否充足
     */
    boolean checkStock(Long medicineId, Integer requiredQuantity);
    /**
     * 根据ID查询药品信息
     * @param medicineId 药品ID
     * @return 药品信息
     */
    Medicine getById(Long medicineId);
}
