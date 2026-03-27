package zjc.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ScheduleListVo {
    private Long id;
    private Long doctorId;
    private String doctorName;
    private LocalDate scheduleDate;
    private String timeSlot;
    private Integer maxAppointments;
    private Integer bookedCount;
    private String status;
    private LocalDateTime createTime;
}
