package zjc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

// 价目表
@Data
@TableName("inspection_price")
public class InspectionPrice {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String itemCode;
    private String itemName;
    private String categoryCode;
    private String categoryName;
    private BigDecimal price;
    private Integer status;
}
