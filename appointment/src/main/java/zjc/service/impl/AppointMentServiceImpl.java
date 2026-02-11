package zjc.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import zjc.Vo.PageResult;
import zjc.dto.AppointmentDto;
import zjc.entity.Appointment;
import zjc.mapper.AppointmentMapper;
import zjc.service.AppointMentService;
import zjc.utils.SecurityContextUtil;
import zjc.vo.DoctorScheduleVo;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Random;

@Service
public class AppointMentServiceImpl implements AppointMentService {
    @Autowired
    private AppointmentMapper AppointmentMapper;
    /*
    查看医生排班
     */
    @Override
    public PageResult<DoctorScheduleVo> listPage(LocalDate date, Integer pageNum, Integer pageSize) {
        // 1. 开启分页（PageHelper核心）
        PageHelper.startPage(pageNum, pageSize);
        //查询排班及对应医生信息
        List<DoctorScheduleVo>  DoctorScheduleVos = AppointmentMapper.selectPageList(date);
        // 3. 封装分页信息
        PageInfo<DoctorScheduleVo> pageInfo = new PageInfo<>(DoctorScheduleVos);
        // 4. 构造分页结果返回
        return new PageResult<>(
                pageInfo.getTotal(), // 总记录数
                pageInfo.getPages(), // 总页数
                pageInfo.getList()   // 当前页数据
        );
    }

    @Override
    public void addAppointment(AppointmentDto  appointmentDto) {
        // 1. 生成预约单号（格式：APT+年月日+3位随机数，可根据业务优化为序列号）
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(new Date());
        String randomNum = String.format("%03d", new Random().nextInt(999));
        String appointmentNo = "APT" + dateStr + randomNum;
        Appointment appointment = new Appointment();
        BeanUtils.copyProperties(appointmentDto, appointment);
        appointment.setAppointmentNo(appointmentNo);
        appointment.setOwnerId(SecurityContextUtil.getCurrentUserId());
        appointment.setCreateTime(LocalDateTime.now());
        //查看预约医生状态
        String status=AppointmentMapper.selectbydoctorid(appointment.getDoctorId());
        if (status!="AVAILABLE")
        {
            throw new RuntimeException("预约医生状态异常");
        }
        // 2. 设置默认状态（待确认）
        if (appointment.getStatus() == null) {
            appointment.setStatus("PENING");
        }
        // 3. 调用Mapper插入数据
        AppointmentMapper.addAppointment(appointment);
    }
}
