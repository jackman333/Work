package zjc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import zjc.Vo.PageResult;
import zjc.dto.ConsultationDto;
import zjc.dto.CreateTestSheetDto;
import zjc.dto.MedicalRecordDTO;
import zjc.dto.PrescriptionDTO;
import zjc.entity.Consultation;
import zjc.result.Result;
import zjc.service.ConsultationService;
import zjc.service.InspectionTestSheetService;
import zjc.service.InventoryService;
import zjc.service.MedicalRecordService;
import zjc.service.PrescriptionService;
import zjc.vo.CategoryOptionVo;
import zjc.vo.ConsultationListVo;
import zjc.vo.CreateTestSheetVo;
import zjc.vo.DoctorConsultationVo;
import zjc.vo.DoctorScheduleVo;
import zjc.vo.MedicalRecordListVo;
import zjc.vo.MedicineOptionVo;
import zjc.vo.OwnerWithPetsVo;
import zjc.vo.PrescriptionDetailVo;
import zjc.vo.PriceItemOptionVo;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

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
    @Autowired
    private InventoryService inventoryService;

    @PreAuthorize("hasRole('ROLE_NURSE')")
    @PostMapping("/add")
    public Result add(@RequestBody ConsultationDto consultationDto){
        return consultationService.add(consultationDto);
    }

    @PreAuthorize("hasRole('ROLE_NURSE')")
    @GetMapping("/owner/pets")
    public Result<OwnerWithPetsVo> getOwnerWithPets(@RequestParam String username) {
        return Result.success(consultationService.getOwnerWithPetsByUsername(username));
    }

    /**
     * 护士查询当日医生排班信息
     */
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @GetMapping("/schedule/today")
    public Result<PageResult<DoctorScheduleVo>> getTodayDoctorSchedule(
            @RequestParam LocalDate date,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<DoctorScheduleVo> pageResult = consultationService.getTodayDoctorSchedule(date, pageNum, pageSize);
        if (pageResult.getTotal() == 0) {
            return Result.fail("该时间无医生排班");
        }
        return Result.success(pageResult);
    }
    /**
     * 无预约登记诊疗
     */
    @PreAuthorize("hasRole('ROLE_NURSE')")
    @PostMapping("/noap/add")
    public Result noapadd(@RequestBody ConsultationDto consultationDto){
        return consultationService.addnoap(consultationDto);
    }
    /**
     * 宠物主人查询
     */
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @GetMapping("/owner/consultations")
    public Result<PageResult<ConsultationListVo>> getOwnerConsultations(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(consultationService.getOwnerConsultationList(pageNum, pageSize));
    }
    /**
     * 宠物主人查询
     */
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @GetMapping("/owner/prescription/{consultationNo}")
    public Result<PrescriptionDetailVo> getPrescription(@PathVariable String consultationNo) {
        return Result.success(prescriptionService.getPrescriptionByConsultationNo(consultationNo));
    }
    /*
    医生初步诊疗
     */
    @PreAuthorize("hasRole('ROLE_DOCTOR')")
    @PostMapping("/firsttreat")
    public Result startTreat(@RequestBody Consultation  consultation){
        Result result=consultationService.treat(consultation);
        return result;
    }
    /*
    获取检验分类
     */
    @GetMapping("/sheet/gettypes")
    public Result<List<CategoryOptionVo>> getCategories() {
        return Result.success(inspectionTestSheetService.getCategoryOptions());
    }
    /*
    获取检验项目
     */
    @GetMapping("/sheet/getitems")
    public Result<List<PriceItemOptionVo>> getItems(@RequestParam String categoryCode) {
        return Result.success(inspectionTestSheetService.getItemOptions(categoryCode));
    }
    /*
    创建检验单
     */
    @PreAuthorize("hasRole('ROLE_DOCTOR')")
    @PostMapping("/sheet/createcheck")
    public Result<CreateTestSheetVo> check(@RequestBody CreateTestSheetDto createTestSheetDto ){
        CreateTestSheetVo  result=inspectionTestSheetService.createInspectionSheet(createTestSheetDto);
        return Result.success(result);
    }
    /*
    查询检验单
     */
    @GetMapping("/sheet/{consultationNo}")
    public Result<CreateTestSheetVo> getSheet(@PathVariable String consultationNo) {
        return Result.success(inspectionTestSheetService.getSheetDetail(consultationNo));
    }
    /*
    上传电子病历
     */
    @PreAuthorize("hasRole('ROLE_DOCTOR')")
    @PostMapping("/uploarecord")
    public Result uploarecord(@RequestBody MedicalRecordDTO dto){
        return medicalRecordService.uploarecord(dto);
    }
    /*
    获取可用药品列表
     */
    @GetMapping("/medicines/available")
    public Result<List<MedicineOptionVo>> getAvailableMedicines() {
        List<Map<String, Object>> medicines = inventoryService.getAvailableMedicines();
        List<MedicineOptionVo> result = medicines.stream().map(map -> {
            MedicineOptionVo vo = new MedicineOptionVo();
            vo.setMedicineId(((Number) map.get("medicine_id")).longValue());
            vo.setMedicineName((String) map.get("medicine_name"));
            return vo;
        }).toList();
        return Result.success(result);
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
    医生获取今日完成诊疗数
     */
    @PreAuthorize("hasRole('ROLE_DOCTOR')")
    @GetMapping("doctor/get/finish")
    public Result<Integer> getFinishToday(){
        Result result=consultationService.selectfinishtoday();
        return result;
    }

    /**
     * 宠物主人查询病例档案
     */
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @GetMapping("/owner/medical-records")
    public Result<PageResult<MedicalRecordListVo>> getOwnerMedicalRecords(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String petName) {
        return Result.success(medicalRecordService.getOwnerMedicalRecords(pageNum, pageSize, petName));
    }

    /**
     * 医生查询今日接诊单列表
     */
    @PreAuthorize("hasRole('ROLE_DOCTOR')")
    @GetMapping("/doctor/today-consultations")
    public Result<PageResult<DoctorConsultationVo>> getDoctorTodayConsultations(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String consultationNo) {
        return Result.success(consultationService.getDoctorTodayConsultations(pageNum, pageSize, consultationNo));
    }
}
