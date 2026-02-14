package zjc.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import zjc.Service.PetOwnerService;
import zjc.Service.PetService;
import zjc.Vo.PageResult;
import zjc.entity.Pet;
import zjc.entity.PetAddDTO;
import zjc.entity.PetOwner;
import zjc.entity.PetVaccineRecord;
import zjc.result.Result;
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
        boolean success = petService.addVaccine(petVaccineRecord);
        return success ? Result.success(true) : Result.fail("宠物疫苗记录添加失败");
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
     * 根据ID查询单条宠物主人信息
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
     * GET请求：/pet-owner/page?pageNum=1&pageSize=10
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

    /**
     * 修改宠物主人信息
     * PUT请求：/pet-owner
     * 请求体：JSON格式的PetOwner对象（id必填）
     */
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @PutMapping
    public Result<Void> update(@RequestBody PetOwner petOwner) {
        boolean success = petOwnerService.update(petOwner);
        if (success) {
            return Result.success();
        }
        return Result.fail("修改失败，请检查ID是否存在");
    }

    //todo 查看宠物病例、查看处方、查看收费
}
