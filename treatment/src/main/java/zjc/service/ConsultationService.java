package zjc.service;

import zjc.dto.ConsultationDto;
import zjc.entity.Consultation;
import com.baomidou.mybatisplus.extension.service.IService;
import zjc.result.Result;
import zjc.vo.ConsultationListVo;
import zjc.vo.DoctorConsultationVo;
import zjc.vo.DoctorScheduleVo;
import zjc.vo.OwnerWithPetsVo;
import zjc.Vo.PageResult;

import java.time.LocalDate;

public interface ConsultationService extends IService<Consultation> {

    Result add(ConsultationDto consultationDto);

    OwnerWithPetsVo getOwnerWithPetsByUsername(String username);

    Result addnoap(ConsultationDto consultationDto);

    Result treat(Consultation  consultation);
    void UpdateStatus(Long consultationId);

    Result selectfinishtoday();

    PageResult<ConsultationListVo> getOwnerConsultationList(Integer pageNum, Integer pageSize);

    /**
     * 查询当日医生排班信息
     */
    PageResult<DoctorScheduleVo> getTodayDoctorSchedule(LocalDate date, Integer pageNum, Integer pageSize);

    /**
     * 医生查询今日接诊单列表
     */
    PageResult<DoctorConsultationVo> getDoctorTodayConsultations(Integer pageNum, Integer pageSize, String consultationNo);
}
