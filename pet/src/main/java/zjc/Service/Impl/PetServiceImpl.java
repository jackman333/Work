package zjc.Service.Impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import zjc.Vo.PageResult;
import zjc.entity.*;
import zjc.exception.BusinessException;
import zjc.Mapper.PetMapper;
import zjc.Service.PetService;
import org.springframework.stereotype.Service;
import zjc.result.Result;
import zjc.utils.SecurityContextUtil;

import java.time.LocalDateTime;

@Service
public class PetServiceImpl extends ServiceImpl<PetMapper, Pet>
    implements PetService {
    @Autowired
    private PetMapper petMapper;

    @Override
    public boolean addPet(PetAddDTO petAddDTO) {
        Pet pet = new Pet();
        BeanUtils.copyProperties(petAddDTO, pet);
        Long userId = SecurityContextUtil.getCurrentUserId();
        pet.setOwnerId(userId);
        pet.setStatus("NORMAL");
        pet.setCreateTime(LocalDateTime.now());
        return save(pet);
    }

    @Override
    public PetVO getPetById(Long id) {
        Long userId = SecurityContextUtil.getCurrentUserId();
        Pet pet = petMapper.selectById(id);
        if (pet == null)
        {
            throw new BusinessException(404, "宠物不存在");
        }
        if (!pet.getOwnerId().equals(userId))
        {
            throw new BusinessException(403, "无权限操作此宠物信息");
        }
        PetVO petVO = new PetVO();
        BeanUtils.copyProperties(pet, petVO);
        return petVO;
    }

    @Override
    public boolean updatePet(PetUpdateDTO petUpdateDTO) {
        Long userId = SecurityContextUtil.getCurrentUserId();
        Pet pet0 = petMapper.selectById(userId);
        if (pet0 == null){
            throw new BusinessException(404, "宠物信息不存在，无法更新");
        }
        Pet pet = new Pet();
        BeanUtils.copyProperties(petUpdateDTO, pet);
        return updateById(pet);
    }

    @Override
    public boolean removePetById(Long id) {
        return removeById(id);
    }

    @Override
    public Result addVaccine(PetVaccineRecord petVaccineRecord) {
        try {
            petVaccineRecord.setCreateTime(LocalDateTime.now());
            petMapper.addvaccine(petVaccineRecord);
        }
        catch (Exception e) {
            log.error("疫苗添加失败: "+e.getMessage());
            throw new BusinessException(500, "疫苗添加失败，请稍后重试");
        }
        return Result.success("疫苗添加成功");
    }

    @Override
    public PageResult<PetVaccineRecord> getByPetId(Integer pageNum, Integer pageSize, Long petId) {
        try {
            Page<PetVaccineRecord> page = new Page<>(pageNum, pageSize);
            Page<PetVaccineRecord> result = petMapper.getByPetId(page, petId);
            return new PageResult<>(
                    result.getTotal(),
                    (int) result.getPages(),
                    result.getRecords()
            );
        }
        catch (Exception e) {
            log.error("疫苗查询失败: "+e.getMessage());
        }
        return null;
    }
}




