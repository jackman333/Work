package zjc.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import zjc.entity.PetAddDTO;
import zjc.entity.PetUpdateDTO;
import zjc.entity.PetVO;
import zjc.Service.PetService;
import zjc.entity.PetVaccineRecord;
import zjc.result.Result;

@RestController
@RequestMapping("/pet")
public class PetController {
    @Autowired
    private PetService petService;
    // 根据ID查询宠物
    @GetMapping("/{id}")
    public Result<PetVO> getPetById(@PathVariable Long id) {
        PetVO petVO = petService.getPetById(id);
        return petVO != null ? Result.success(petVO) : Result.fail("宠物不存在");
    }
    /*
    宠物疫苗记录 todo
     */
    @PostMapping("/vaccine")
    @PreAuthorize("hasRole('ROLE_OWNER')")
    public Result<Boolean> addVaccineRecord(@RequestBody PetVaccineRecord petVaccineRecord) {
        boolean success = petService.addVaccine(petVaccineRecord);
        return success ? Result.success(true) : Result.fail("宠物添加失败");
    }
    // 更新宠物信息
    @PutMapping("/update")
    @PreAuthorize("hasRole('ROLE_OWNER')")
    public Result<Boolean> updatePet(@Validated @RequestBody PetUpdateDTO petUpdateDTO) {
        boolean success = petService.updatePet(petUpdateDTO);
        return success ? Result.success(true) : Result.fail("宠物更新失败");
    }

    // 删除宠物
    @DeleteMapping("/{id}")
    public Result<Boolean> removePetById(@PathVariable Long id) {
        boolean success = petService.removePetById(id);
        return success ? Result.success(true) : Result.fail("宠物删除失败");
    }
}
