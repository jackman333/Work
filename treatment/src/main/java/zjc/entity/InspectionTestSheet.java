package zjc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// 检验单主表
@Data
@TableName("inspection_test_sheet")
public class InspectionTestSheet {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String sheetNo;
    private Long consultationId;
    private Long petId;
    private Long doctorId;
    private String primaryCategory;
    private String status;
    private BigDecimal totalAmount;
    private LocalDateTime createTime;
    @TableField(exist = false)
    private List<InspectionItemDetail> items;
}