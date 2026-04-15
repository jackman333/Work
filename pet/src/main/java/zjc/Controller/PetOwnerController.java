package zjc.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import zjc.Service.PetOwnerService;
import zjc.Service.PetService;
import zjc.Vo.PageResult;
import zjc.entity.Pet;
import zjc.entity.PetAddDTO;
import zjc.entity.PetOwner;
import zjc.entity.PetVaccineRecord;
import zjc.exception.BusinessException;
import zjc.filetype.FileType;
import zjc.result.Result;
import zjc.service.OwnerService;
import zjc.upload.OssService;
import zjc.utils.SecurityContextUtil;

import java.util.List;

/*
宠物主人操作
 */
@RestController
@RequestMapping("/petowner")
public class PetOwnerController {


    @Autowired
    private PetOwnerService petOwnerService;
    @Autowired
    private PetService petService;
    @Autowired
    private OssService ossService;

    /*
    宠物建档
     */
    @PostMapping("/add")
    @PreAuthorize("hasRole('ROLE_OWNER')")
    public Result<Boolean> addPet(@Validated @RequestBody PetAddDTO petAddDTO) {
        boolean success = petService.addPet(petAddDTO);
        return success ? Result.success(true) : Result.fail("宠物添加失败");
    }

    /*
    新增宠物疫苗记录
     */
    @PostMapping("/vaccine")
    @PreAuthorize("hasRole('ROLE_OWNER')")
    public Result<Boolean> addVaccineRecord(@RequestBody PetVaccineRecord petVaccineRecord) {
        Result success = petService.addVaccine(petVaccineRecord);
        return success;
    }

    /*
    查询宠物疫苗记录
     */
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @GetMapping("findrecordbyid")
    public Result<PageResult<PetVaccineRecord>> getByPetId(
            @RequestParam(defaultValue = "1") Integer pageNum, // 默认第1页
            @RequestParam(defaultValue = "10") Integer pageSize, // 默认每页10条
            @RequestParam    Long petId) {
        if (petId == null || petId <= 0)
            return Result.fail("参数错误");
        PageResult<PetVaccineRecord>  petVaccineRecords = petService.getByPetId(pageNum, pageSize, petId);
        if (petVaccineRecords == null) {
            return Result.fail("宠物疫苗记录不存在或已删除");
        }
        return Result.success(petVaccineRecords);
    }
    /**
     * 根据ID查询宠物主人信息
     * GET请求：/pet-owner/{id}
     */
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @GetMapping("findbyid")
    public Result<PetOwner> getById() {
        Long userid=SecurityContextUtil.getCurrentUserId();
        PetOwner petOwner = petOwnerService.getById(userid);
        if (petOwner == null) {
            return Result.fail("宠物主人不存在或已删除");
        }
        return Result.success(petOwner);
    }
     /**
     * 分页查询宠物列表
     * GET请求：/pet-owner/page
     */
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @GetMapping("/page")
    public Result<PageResult<Pet>> listPage(
            @RequestParam(defaultValue = "1") Integer pageNum, // 默认第1页
            @RequestParam(defaultValue = "10") Integer pageSize // 默认每页10条
    ) {
        PageResult<Pet> pageResult = petOwnerService.listPage(pageNum, pageSize);
        return Result.success(pageResult);
    }

  /*
  修改宠物主人信息
   */
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @PutMapping
    public Result<Void> update(@RequestBody PetOwner petOwner) {
        petOwnerService.update(petOwner);
        return Result.success();
    }

    /*
    查询预约记录
     */
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @GetMapping("/confirmed")
    public Result getConfirmedAppointments() {
        PageResult pageResult= petOwnerService.getAppointments();
        return Result.success(pageResult);
    }
    /*
    查询待就诊数
     */
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @GetMapping("/waiting")
    public Result getWaitingAppointments() {
        return petOwnerService.getWaitingAppointments();
    }
    /*
    查询已完成预约数
     */
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @GetMapping("/finished")
    public Result getFinishedAppointments() {
        return petOwnerService.getFinishedAppointments();
    }

    /*
    宠物主人上传头像
     */
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new BusinessException(400, "文件名无效，请选择正确的文件");
        }
        String suffix = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        if (!FileType.ALLOWED_IMAGE_TYPES.contains(suffix)) {
            throw new BusinessException(400, "只支持图片格式: jpg, jpeg, png, gif, webp");
        }

        String avatarUrl = ossService.uploadFile(file);
        Long ownerId = SecurityContextUtil.getCurrentUserId();
        petOwnerService.updateAvatar(ownerId, avatarUrl);

        return Result.success(avatarUrl);
    }
}
