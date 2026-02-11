package zjc.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import zjc.Service.PetOwnerService;
import zjc.Service.PetService;
import zjc.Vo.PageResult;
import zjc.entity.PetAddDTO;
import zjc.entity.PetOwner;
import zjc.result.Result;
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

    /**
     * 根据ID查询单条宠物主人信息
     * GET请求：/pet-owner/{id}
     */
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @GetMapping("findbyid/{id}")
    public Result<PetOwner> getById(@PathVariable("id") Long id) {
        //todo id如何从token获取？
        PetOwner petOwner = petOwnerService.getById(id);
        if (petOwner == null) {
            return Result.fail("宠物主人不存在或已删除");
        }
        return Result.success(petOwner);
    }
    //todo 修改为分页查询宠物列表
    /**
     * 分页查询宠物主人列表
     * GET请求：/pet-owner/page?pageNum=1&pageSize=10
     */
    @PreAuthorize("hasRole('ROLE_OWNER')")
    @GetMapping("/page")
    public Result<PageResult<PetOwner>> listPage(
            @RequestParam(defaultValue = "1") Integer pageNum, // 默认第1页
            @RequestParam(defaultValue = "10") Integer pageSize // 默认每页10条
    ) {
        PageResult<PetOwner> pageResult = petOwnerService.listPage(pageNum, pageSize);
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

    //todo 查看宠物病例、修改宠物信息
}
