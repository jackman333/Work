package zjc.vo;

import lombok.Data;

import java.math.BigDecimal;
/*
* 收费单支付方式
 */
@Data
public class PaymentMethodVo {
    private String method;
    private String methodName;
    private BigDecimal amount;
    private BigDecimal percentage;
}
