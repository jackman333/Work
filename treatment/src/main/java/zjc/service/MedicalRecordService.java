package zjc.service;

import zjc.entity.MedicalRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import zjc.result.Result;

/**
* @author jack'man
* @description 针对表【medical_record(电子病历表)】的数据库操作Service
* @createDate 2026-02-15 15:54:37
*/
public interface MedicalRecordService extends IService<MedicalRecord> {

    Result uploarecord(MedicalRecord medicalRecord);
}
