package zjc.enums;

import lombok.Getter;

/**
 * 收费项目类型枚举
 */
@Getter
public enum BillItemTypeEnum {
    MEDICINE("MEDICINE", "药品费"),
    INSPECTION("INSPECTION", "检验费"),
    APPOINTMENT("APPOINTMENT", "预约费"),
    CONSULTATION("CONSULTATION", "医生诊疗费");
    
    private final String code;
    private final String name;
    
    BillItemTypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }
}
