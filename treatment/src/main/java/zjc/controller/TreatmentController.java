package zjc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import zjc.dto.ConsultationDto;
import zjc.dto.CreateTestSheetDto;
import zjc.dto.PrescriptionDTO;
import zjc.entity.Consultation;
import zjc.entity.MedicalRecord;
import zjc.result.Result;
import zjc.service.ConsultationService;
import zjc.service.InspectionTestSheetService;
import zjc.service.MedicalRecordService;
import zjc.service.PrescriptionService;
import zjc.vo.CategoryOptionVo;
import zjc.vo.CreateTestSheetVo;
import zjc.vo.PriceItemOptionVo;

import java.util.List;

@RestController
@RequestMapping("/treatment")
public class TreatmentController {
    @Autowired
    private ConsultationService consultationService;
    @Autowired
    private InspectionTestSheetService inspectionTestSheetService;
    @Autowired
    private MedicalRecordService medicalRecordService;
    @Autowired
    private PrescriptionService prescriptionService;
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
    //无预约
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @PostMapping("/noap/add")
    public Result noapadd(@RequestBody ConsultationDto  consultationDto){
        Result result=consultationService.addnoap(consultationDto);
        return result;
    }




    /*
    医生诊疗
     */
    @PreAuthorize("hasRole('ROLE_DOCTOR')")
    @PostMapping("/firsttreat")
    public Result startTreat(@RequestBody Consultation  consultation){
        Result result=consultationService.treat(consultation);
        return result;
    }


     /*
    开具检验单
     */

    //查看分类
    @GetMapping("/sheet/gettypes")
    public Result<List<CategoryOptionVo>> getCategories() {
        return Result.success(inspectionTestSheetService.getCategoryOptions());
    }
    //获取项目
    @GetMapping("/sheet/getitems")
    public Result<List<PriceItemOptionVo>> getItems(@RequestParam String categoryCode) {
        return Result.success(inspectionTestSheetService.getItemOptions(categoryCode));
    }
    //创建检验单
    @PreAuthorize("hasRole('ROLE_DOCTOR')")
    @PostMapping("/sheet/createcheck")
    public Result<CreateTestSheetVo> check(@RequestBody CreateTestSheetDto createTestSheetDto ){
        CreateTestSheetVo  result=inspectionTestSheetService.createInspectionSheet(createTestSheetDto);
        return Result.success(result);
    }


    //查询检验单详情
    @GetMapping("/sheet/{id}")
    public Result<CreateTestSheetVo> getSheet(@PathVariable Long id) {
        return Result.success(inspectionTestSheetService.getSheetDetail(id));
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
    @PreAuthorize("hasRole('ROLE_DOCTOR')")
    @PostMapping("/prescription")
    public Result prescription(@RequestBody PrescriptionDTO dto){
        Result result=prescriptionService.createPrescription(dto);
        return result;
    }


    /*
    医生工作台统计
     */

    //医生查看完成诊疗数
    @PreAuthorize("hasRole('ROLE_DOCTOR')")
    @GetMapping("doctor/get/finish")
    public Result<Integer> getFinishToday(){
        Result result=consultationService.selectfinishtoday();
        return result;
    }
}
