package zjc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import zjc.Vo.PageResult;
import zjc.entity.SysOperationLog;
import zjc.mapper.SysOperationLogMapper;
import zjc.service.SysOperationLogService;

@Service
public class SysOperationLogServiceImpl extends ServiceImpl<SysOperationLogMapper, SysOperationLog>
        implements SysOperationLogService {

    @Autowired
    private SysOperationLogMapper sysOperationLogMapper;
    /**
     * 异步保存操作日志
     * @param log
     */
    @Async
    @Override
    public void saveLog(SysOperationLog log) {
        sysOperationLogMapper.insert(log);
    }
    /**
     * 分页查询操作日志列表
     * @param pageNum
     * @param pageSize
     * @return
     */
    @Override
    public PageResult<SysOperationLog> listPage(Integer pageNum, Integer pageSize) {
        Page<SysOperationLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(SysOperationLog::getCreateTime);
        Page<SysOperationLog> result = sysOperationLogMapper.selectPage(page, wrapper);
        return new PageResult<>(
                result.getTotal(),
                (int) result.getPages(),
                result.getRecords());
    }
}
