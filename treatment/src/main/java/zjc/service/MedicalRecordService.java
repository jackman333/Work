package zjc.service;

import zjc.Vo.PageResult;
import zjc.dto.MedicalRecordDTO;
import zjc.entity.MedicalRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import zjc.result.Result;
import zjc.vo.MedicalRecordListVo;

public interface MedicalRecordService extends IService<MedicalRecord> {

    Result uploarecord(MedicalRecordDTO dto);

    PageResult<MedicalRecordListVo> getOwnerMedicalRecords(Integer pageNum, Integer pageSize, String petName);
}
