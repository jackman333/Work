package zjc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import zjc.enums.CategoryStatusEnum;

import java.time.LocalDateTime;

@TableName(value = "medicine_category")
@Data
public class MedicineCategory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String categoryName;
    private String description;
    private CategoryStatusEnum status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
