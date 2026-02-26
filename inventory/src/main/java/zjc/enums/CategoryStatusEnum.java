package zjc.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum CategoryStatusEnum {
    DISABLED(0, "禁用"),
    ENABLED(1, "启用");

    @EnumValue
    private final Integer dbValue;
    private final String desc;

    CategoryStatusEnum(Integer dbValue, String desc) {
        this.dbValue = dbValue;
        this.desc = desc;
    }

    public static CategoryStatusEnum getByDbValue(Integer dbValue) {
        for (CategoryStatusEnum status : values()) {
            if (status.getDbValue().equals(dbValue)) {
                return status;
            }
        }
        throw new IllegalArgumentException("无效的分类状态：" + dbValue);
    }
}
