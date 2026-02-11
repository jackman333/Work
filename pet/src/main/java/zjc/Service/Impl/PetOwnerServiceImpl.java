package zjc.Service.Impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import zjc.Mapper.OwnerMapper;
import zjc.Service.PetOwnerService;

import zjc.Vo.PageResult;
import zjc.entity.PetOwner;

import java.util.List;
@Service
public class PetOwnerServiceImpl implements PetOwnerService {
    @Autowired
    private OwnerMapper ownerMapper;

    @Override
    public PetOwner getById(Long id) {
        // 参数校验
        if (id == null || id <= 0) {
            return null;
        }
        return ownerMapper.selectById(id);
    }

    @Override
    public zjc.Vo.PageResult<PetOwner> listPage(Integer pageNum, Integer pageSize) {
        // 1. 开启分页（PageHelper核心）
        PageHelper.startPage(pageNum, pageSize);
        // 2. 查询数据（自动分页）
        List<PetOwner> ownerList = ownerMapper.selectPageList();
        // 3. 封装分页信息
        PageInfo<PetOwner> pageInfo = new PageInfo<>(ownerList);
        // 4. 构造分页结果返回
        return new PageResult<>(
                pageInfo.getTotal(), // 总记录数
                pageInfo.getPages(), // 总页数
                pageInfo.getList()   // 当前页数据
        );
    }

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
