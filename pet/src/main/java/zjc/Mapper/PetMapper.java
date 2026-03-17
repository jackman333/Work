package zjc.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.*;
import zjc.entity.Pet;
import zjc.entity.PetVaccineRecord;

@Mapper
public interface PetMapper extends BaseMapper<Pet> {

    int addvaccine(PetVaccineRecord petVaccineRecord);

    Page<PetVaccineRecord> getByPetId(Page<PetVaccineRecord> page, @Param("petId") Long petId);
}




