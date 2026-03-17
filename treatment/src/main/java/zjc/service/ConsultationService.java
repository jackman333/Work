package zjc.service;

import zjc.dto.ConsultationDto;
import zjc.entity.Consultation;
import com.baomidou.mybatisplus.extension.service.IService;
import zjc.result.Result;

/**
* @author jack'man
* @description 针对表【consultation(就诊记录表)】的数据库操作Service
* @createDate 2026-02-14 15:39:48
*/
public interface ConsultationService extends IService<Consultation> {

    Result add(ConsultationDto consultationDto);

    Result addnoap(ConsultationDto consultationDto);

    Result treat(Consultation  consultation);
    void UpdateStatus(Long consultationId);

    Result selectfinishtoday();
}
