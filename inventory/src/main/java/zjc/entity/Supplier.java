package zjc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@TableName(value = "supplier")
@Data
public class Supplier {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String supplierName;
    private String contactPerson;
    private String phone;
    private String address;
    private String businessLicense;
    private Object status;
    private LocalDateTime createTime;
}
