package zjc.constants;

import lombok.Getter;

/**
 * 支付方式枚举类
 * 对应数据库字段 payment_method (ENUM('CASH','WECHAT','ALIPAY','CARD','INSURANCE'))
 * @author 开发者
 * @date 2026-02-24
 */
@Getter
public enum PaymentMethodEnum {
    /** 现金支付 */
    CASH("CASH", "现金"),

    /** 微信支付 */
    WECHAT("WECHAT", "微信"),

    /** 支付宝支付 */
    ALIPAY("ALIPAY", "支付宝"),

    /** 银行卡支付 */
    CARD("CARD", "银行卡"),

    /** 保险支付 */
    INSURANCE("INSURANCE", "保险");

    /**
     * 数据库存储的枚举值（与数据库字段完全一致）
     */
    private final String dbValue;

    /**
     * 中文描述（用于前端展示、日志输出等）
     */
    private final String desc;

    /**
     * 构造方法
     * @param dbValue 数据库存储值
     * @param desc 中文描述
     */
    PaymentMethodEnum(String dbValue, String desc) {
        this.dbValue = dbValue;
        this.desc = desc;
    }

    /**
     * 根据数据库存储值获取枚举实例（核心方法，用于查询结果映射）
     * @param dbValue 数据库中的支付方式值
     * @return 对应的枚举实例
     * @throws IllegalArgumentException 传入无效值时抛出异常
     */
    public static PaymentMethodEnum getByDbValue(String dbValue) {
        // 空值处理：返回null，避免空指针
        if (dbValue == null || dbValue.trim().isEmpty()) {
            return null;
        }
        // 遍历枚举匹配数据库值
        for (PaymentMethodEnum method : values()) {
            if (method.getDbValue().equals(dbValue)) {
                return method;
            }
        }
        // 匹配失败抛出明确异常，便于排查数据问题
        throw new IllegalArgumentException("无效的支付方式数据库值：" + dbValue
                + "，允许的值：CASH/WECHAT/ALIPAY/CARD/INSURANCE");
    }
}
