package zjc.service;

import zjc.dto.PrescriptionDTO;
import zjc.result.Result;

/**
 * 处方服务接口
 */
public interface PrescriptionService {

    /**
     * 开具处方并扣减库存
     * @param dto 处方信息
     * @return 操作结果
     */
    Result<String> createPrescription(PrescriptionDTO dto);
}
