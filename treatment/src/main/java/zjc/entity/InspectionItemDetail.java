package zjc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// 检验项目明细
@Data
@TableName("inspection_item_detail")
public class InspectionItemDetail {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long sheetId;
    private String itemCode;
    private String itemName;
    private String categoryCode;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal subtotal;
    private LocalDateTime createTime;
}
