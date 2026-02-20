package zjc.Service.Impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import zjc.Mapper.OwnerMapper;
import zjc.Service.PetOwnerService;

import zjc.Vo.PageResult;
import zjc.entity.Pet;
import zjc.entity.PetOwner;
import zjc.result.Result;
import zjc.utils.SecurityContextUtil;

import java.util.List;
@Slf4j
@Service
public class PetOwnerServiceImpl implements PetOwnerService {
    @Autowired
    private OwnerMapper ownerMapper;

    /*
    根据ID查询单条宠物主人信息
     */
    @Override
    public PetOwner getById(Long id) {
        // 参数校验
        if (id == null || id <= 0) {
            return null;
        }
        return ownerMapper.selectById(id);
    }
    /*
    分页查询宠物列表
     */
    @Override
    public zjc.Vo.PageResult<Pet> listPage(Integer pageNum, Integer pageSize) {
        // 1. 开启分页（PageHelper核心）
        PageHelper.startPage(pageNum, pageSize);
        Long userid= SecurityContextUtil.getCurrentUserId();
        // 2. 查询数据（自动分页）
        try {
            List<Pet> petList = ownerMapper.selectPageList(userid);
            // 3. 封装分页信息
            PageInfo<Pet> pageInfo = new PageInfo<>(petList);
            // 4. 构造分页结果返回
            return new PageResult<>(
                    pageInfo.getTotal(), // 总记录数
                    pageInfo.getPages(), // 总页数
                    pageInfo.getList()   // 当前页数据
            );
        }catch (Exception e)
        {
            log.error("宠物查询失败: "+e.getMessage());
        }
        return null;
    }

    /*
    修改宠物主人信息
     */
    @Override
    public boolean update(PetOwner petOwner) {
        // 参数校验：ID为必填
        if (petOwner == null || petOwner.getId() == null) {
            return false;
        }
        // 调用Mapper修改，受影响行数>0则成功
        return ownerMapper.updateById(petOwner) > 0;
    }
}
