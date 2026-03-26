package zjc.service;

import zjc.dto.MedicalRecordDTO;
import zjc.entity.MedicalRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import zjc.result.Result;

public interface MedicalRecordService extends IService<MedicalRecord> {

    Result uploarecord(MedicalRecordDTO dto);
}
