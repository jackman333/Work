package zjc.enums;
/*
预警状态枚举
 */
public enum AlertStatus {
    PENDING("待处理"),
    RESOLVED("已处理");

    private final String description;

    AlertStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
