package zjc.Service;

import zjc.Vo.PageResult;
import zjc.entity.*;
import com.baomidou.mybatisplus.extension.service.IService;
import zjc.result.Result;

import java.util.List;

/**
* @author jack'man
* @description 针对表【pet(宠物档案表)】的数据库操作Service
* @createDate 2026-02-05 15:39:47
*/
public interface PetService extends IService<Pet> {
    // 宠物建档
    boolean addPet(PetAddDTO petAddDTO);

    // 根据ID查询宠物详情
    PetVO getPetById(Long id);


    // 更新宠物信息
    boolean updatePet(PetUpdateDTO petUpdateDTO);

    // 根据ID删除宠物（物理删除，如需逻辑删除可配置MyBatis-Plus）
    boolean removePetById(Long id);

    Result addVaccine(PetVaccineRecord petVaccineRecord);

    PageResult<PetVaccineRecord> getByPetId( Integer pageNum, Integer pageSize,Long petId);

}
