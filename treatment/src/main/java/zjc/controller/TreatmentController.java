package zjc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import zjc.dto.ConsultationDto;
import zjc.entity.Consultation;
import zjc.result.Result;
import zjc.service.ConsultationService;

@RestController
@RequestMapping("/treatment")
public class TreatmentController {
    @Autowired
    private ConsultationService consultationService;
    /*
    创建就诊记录
     */
    //有预约
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @PostMapping("/add")
    public Result add(@RequestBody ConsultationDto  consultationDto){
        Result result=consultationService.add(consultationDto);
        return result;
    }
    //无预约 todo



    /*
    开具检验单
     */


    /*
    医生诊疗
     */
    @PreAuthorize("hasRole('ROLE_DOCTOR')")
    @PostMapping("/starttreat")
    public Result startTreat(@RequestBody Consultation  consultation){
        Result result=consultationService.Treat(consultation);
        return result;
    }

    /*
    上传电子病例
     */


    /*
    开具处方
     */
}
