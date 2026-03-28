package zjc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import zjc.Dto.UserAddDTO;
import zjc.Vo.PageResult;
import zjc.entity.DoctorSchedule;
import zjc.entity.PetOwner;
import zjc.entity.User;
import zjc.result.Result;
import zjc.vo.DoctorSimpleVo;
import zjc.vo.ScheduleListVo;

import java.time.LocalDate;
import java.util.List;

public interface UserService extends IService<User> {
    User getByUsername(String username);

    List<String> getRoleCodesByUserId(Long userId);

    List<String> getPermCodesByUserId(Long userId);

    void add(User user);

    void addWithRole(UserAddDTO dto);

    User getById(Long id);

    PageResult<User> listPage(Integer pageNum, Integer pageSize);

    boolean update(User user);

    boolean removeById(Long id);

    Result addshedule(DoctorSchedule doctorSchedule);

    PageResult<PetOwner> ownerlistPage(Integer pageNum, Integer pageSize);

    List<DoctorSimpleVo> getAvailableDoctors();

    PageResult<ScheduleListVo> getScheduleList(String doctorName, LocalDate scheduleDate, Integer pageNum, Integer pageSize);

    Result updateSchedule(DoctorSchedule doctorSchedule);

    Result deleteSchedule(Long id);
}
