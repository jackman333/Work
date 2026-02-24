package zjc.service;

import zjc.Dto.PetOwnerDto;
import zjc.entity.PetOwner;

import java.util.List;

public interface OwnerService {
    // 根据用户名查询用户
    PetOwner getByUsername(String username);

    // 根据用户ID查询角色编码
    List<String> getRoleCodesByUserId(Long userId);

    // 根据用户ID查询权限编码
    List<String> getPermCodesByUserId(Long userId);

    void  register(PetOwnerDto petOwnerDto);

    void updatelastLoginTime(PetOwner owner);

//    void update(PetOwner petOwner);
}
