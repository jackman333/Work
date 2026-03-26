package zjc.service;

import zjc.dto.PrescriptionDTO;
import zjc.result.Result;
import zjc.vo.PrescriptionDetailVo;

public interface PrescriptionService {

    Result<String> createPrescription(PrescriptionDTO dto);

    PrescriptionDetailVo getPrescriptionByConsultationNo(String consultationNo);
}
