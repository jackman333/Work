package zjc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import zjc.Dto.PetOwnerDto;
import zjc.exception.BusinessException;
import zjc.mapper.PetOwnerMapper;
import zjc.mapper.UserMapper;
import zjc.service.OwnerService;
import zjc.entity.PetOwner;
import zjc.entity.User;
import zjc.utils.SecurityContextUtil;

import java.time.LocalDateTime;
import java.util.List;
/*
宠物主人服务实现类
 */
@Service
public class OwnerServiceImpl extends ServiceImpl<UserMapper, User> implements OwnerService {
    @Autowired
    private PetOwnerMapper petOwnerMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;

    /*
    宠物主人权限查询逻辑
     */

    // 根据用户名查询用户
    @Override
    public PetOwner getByUsername(String username) {
        return petOwnerMapper.selectByUsername(username);
    }
    // 根据用户ID查询角色编码
    @Override
    public List<String> getRoleCodesByUserId(Long userId) {
        return petOwnerMapper.selectRoleCodesByUserId(userId);
    }
    // 根据用户ID查询权限编码
    @Override
    public List<String> getPermCodesByUserId(Long userId) {
        return petOwnerMapper.selectPermCodesByUserId(userId);
    }



    /*
     *宠物主人注册
     */
    @Override
    public void register(PetOwnerDto petOwnerDto)
    {
        //用户名重复校验
        PetOwner petOwner0 = petOwnerMapper.selectByUsername(petOwnerDto.getUsername());
        if (petOwner0 != null)
        {
            throw new BusinessException(400, "用户名已存在，请更换用户名");
        }
        PetOwner petOwner = new PetOwner();
        BeanUtils.copyProperties(petOwnerDto, petOwner);
        petOwner.setPassword(passwordEncoder.encode(petOwnerDto.getPassword()));
        petOwner.setMemberlevel("NORMAL");
        petOwner.setStatus(1);
        petOwner.setCreateTime(LocalDateTime.now());
        petOwner.setRegisterTime(LocalDateTime.now());
        petOwner.setIs_deleted(0);

        //保存用户
        petOwnerMapper.save(petOwner);
        //添加角色
        petOwnerMapper.AddRole(petOwner.getId(), 3);
    }

    /*
  修改宠物主人登录时间
   */
    @Override
    public void updatelastLoginTime(PetOwner petOwner) {
        petOwner.setLastLoginTime(LocalDateTime.now());
        petOwnerMapper.updateById(petOwner);
    }
}
