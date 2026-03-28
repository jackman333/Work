package zjc.service;

import zjc.dto.InventoryDeductDTO;
import zjc.entity.Medicine;
import zjc.result.Result;

import java.util.List;
import java.util.Map;

public interface InventoryService {

    zjc.result.Result<Long> inbound(zjc.dto.InventoryInboundDTO dto);

    List<InventoryDeductDTO> deductInventory(Long medicineId, Integer requiredQuantity,
                                             Long relatedId, String relatedType, Long operatorId);
    Medicine getById(Long medicineId);

    Result getTodayDrug();

    List<Map<String, Object>> getAvailableMedicines();
}
