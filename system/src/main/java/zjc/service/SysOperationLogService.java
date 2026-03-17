package zjc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import zjc.Vo.PageResult;
import zjc.entity.SysOperationLog;

public interface SysOperationLogService extends IService<SysOperationLog> {

    void saveLog(SysOperationLog log);

    PageResult<SysOperationLog> listPage(Integer pageNum, Integer pageSize);
}
