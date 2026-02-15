package zjc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import zjc.dto.ConsultationDto;
import zjc.entity.Consultation;
import zjc.entity.InspectionTestSheet;
import zjc.entity.MedicalRecord;
import zjc.result.Result;
import zjc.service.ConsultationService;
import zjc.service.InspectionTestSheetService;
import zjc.service.MedicalRecordService;

@RestController
@RequestMapping("/treatment")
public class TreatmentController {
    @Autowired
    private ConsultationService consultationService;
    @Autowired
    private InspectionTestSheetService inspectionTestSheetService;
    @Autowired
    private MedicalRecordService medicalRecordService;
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
//    @PreAuthorize("hasRole('ROLE_NURSE')")
//    @PostMapping("/noap/add")
//    public Result noapadd(@RequestBody ConsultationDto  consultationDto){
//        Result result=consultationService.addnoap(consultationDto);
//        return result;
//    }




    /*
    医生诊疗
     */
    @PreAuthorize("hasRole('ROLE_DOCTOR')")
    @PostMapping("/firsttreat")
    public Result startTreat(@RequestBody Consultation  consultation){
        Result result=consultationService.Treat(consultation);
        return result;
    }


     /*
    开具检验单
     */
    @PreAuthorize("hasRole('ROLE_DOCTOR')")
    @PostMapping("/check")
    public Result check(@RequestBody InspectionTestSheet inspectionTestSheet){
        Result result=inspectionTestSheetService.check(inspectionTestSheet);
        return result;
    }

    /*
    上传电子病例
     */
    @PreAuthorize("hasRole('ROLE_DOCTOR')")
    @PostMapping("/uploarecord")
    public Result uploarecord(@RequestBody MedicalRecord medicalRecord){
        Result result=medicalRecordService.uploarecord(medicalRecord);
        return result;
    }

    /*
    开具处方
     */
//    @PreAuthorize("hasRole('ROLE_DOCTOR')")
//    @PostMapping("/prescription")
//    public Result prescription(@RequestBody Consultation  consultation){
//        Result result=consultationService.prescription(consultation);
//        return result;
//    }
}
