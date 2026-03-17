package zjc.enums;
/*
预警类型枚举
 */
public enum AlertType {
    ZERO_STOCK("零库存预警"),
    LOW_STOCK("低库存预警"),
    EXPIRED("过期预警");

    private final String description;

    AlertType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
