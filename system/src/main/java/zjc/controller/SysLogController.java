package zjc.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import zjc.Vo.PageResult;
import zjc.entity.SysOperationLog;
import zjc.result.Result;
import zjc.service.SysOperationLogService;

@RestController
@RequestMapping("/sys/log")
public class SysLogController {

    @Autowired
    private SysOperationLogService sysOperationLogService;

    /*
    * 查询操作日志
     */
    @PreAuthorize("hasAuthority('sys:log:list')")
    @GetMapping("/list")
    public Result<PageResult<SysOperationLog>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<SysOperationLog> pageResult = sysOperationLogService.listPage(pageNum, pageSize);
        return Result.success(pageResult);
    }

    /*
    * 删除操作日志
     */
    @PreAuthorize("hasAuthority('sys:log:delete')")
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        sysOperationLogService.removeById(id);
        return Result.success();
    }
}
