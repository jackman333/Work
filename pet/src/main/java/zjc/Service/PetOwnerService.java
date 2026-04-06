package zjc.Service;

import zjc.Vo.PageResult;
import zjc.entity.Pet;
import zjc.entity.PetOwner;
import zjc.result.Result;

/**
 * 宠物主人业务逻辑层接口
 */
public interface PetOwnerService {

    /**
     * 根据ID查询单条宠物主人信息
     */
    PetOwner getById(Long id);
    /**
     * 分页查询宠物主人列表
     * @param pageNum 当前页码
     * @param pageSize 每页条数
     */
    PageResult<Pet> listPage(Integer pageNum, Integer pageSize);
    /**
     * 修改宠物主人信息
     */
    void update(PetOwner petOwner);

    PageResult getAppointments();

    Result getWaitingAppointments();

    Result getFinishedAppointments();

    /**
     * 更新宠物主人头像
     */
    void updateAvatar(Long ownerId, String avatarUrl);
}
