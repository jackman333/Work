package zjc.Service.Impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import zjc.Mapper.OwnerMapper;
import zjc.Service.PetOwnerService;

import zjc.Vo.PageResult;
import zjc.entity.AppointmentVo;
import zjc.entity.Pet;
import zjc.entity.PetOwner;
import zjc.result.Result;
import zjc.utils.SecurityContextUtil;

import java.time.LocalDateTime;

@Slf4j
@Service
public class PetOwnerServiceImpl implements PetOwnerService {
    @Autowired
    private OwnerMapper ownerMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public PetOwner getById(Long id) {
        return ownerMapper.selectById(id);
    }

    @Override
    public PageResult<Pet> listPage(Integer pageNum, Integer pageSize) {
        Long userid = SecurityContextUtil.getCurrentUserId();
        try {
            Page<Pet> page = new Page<>(pageNum, pageSize);
            Page<Pet> result = ownerMapper.selectPageList(page, userid);
            return new PageResult<>(
                    result.getTotal(),
                    (int) result.getPages(),
                    result.getRecords()
            );
        } catch (Exception e) {
            log.error("宠物查询失败: " + e.getMessage());
        }
        return null;
    }

    @Override
    public void update(PetOwner petOwner) {
        petOwner.setUpdateTime(LocalDateTime.now());
        log.info("更新宠物主人信息, ID: {}, 密码字段: {}", petOwner.getId(), petOwner.getPassword());
        if (petOwner.getPassword() != null && !petOwner.getPassword().isEmpty()) {
            if (!petOwner.getPassword().startsWith("$2a$") && !petOwner.getPassword().startsWith("$2b$")) {
                String encodedPassword = passwordEncoder.encode(petOwner.getPassword());
                petOwner.setPassword(encodedPassword);
                petOwner.setId(SecurityContextUtil.getCurrentUserId());
                log.info("密码已加密, 新密码: {}", encodedPassword);
            } else {
                log.info("密码已是BCrypt格式，跳过加密");
            }
        } else {
            petOwner.setPassword(null);
            log.info("密码为空，设置为null，不更新密码字段");
        }
        int result = ownerMapper.updateById(petOwner);
        log.info("更新结果: {}", result);
    }

    @Override
    public PageResult<AppointmentVo> getAppointments() {
        Long userid = SecurityContextUtil.getCurrentUserId();
        Page<AppointmentVo> page = new Page<>(1, 4);
        Page<AppointmentVo> result = ownerMapper.getAppointments(page, userid);
        return new PageResult<>(
                result.getTotal(),
                (int) result.getPages(),
                result.getRecords()
        );
    }

    @Override
    public Result getWaitingAppointments() {
        Long userid = SecurityContextUtil.getCurrentUserId();
        Long count = ownerMapper.getWaitingAppointments(userid);
        return Result.success(count);
    }

    @Override
    public Result getFinishedAppointments() {
        Long userid = SecurityContextUtil.getCurrentUserId();
        Long count = ownerMapper.getFinishedAppointments(userid);
        return Result.success(count);
    }

    /**
     * 更新宠物主人头像
     */
    @Override
    public void updateAvatar(Long ownerId, String avatarUrl) {
        PetOwner petOwner = new PetOwner();
        petOwner.setId(ownerId);
        petOwner.setAvatar(avatarUrl);
        petOwner.setUpdateTime(LocalDateTime.now());
        ownerMapper.updateById(petOwner);
    }
}
