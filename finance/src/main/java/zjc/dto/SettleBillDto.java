package zjc.dto;

import lombok.Data;
import zjc.constants.PaymentMethodEnum;

import java.math.BigDecimal;

@Data
public class SettleBillDto {
    private Long billId;
    private BigDecimal discountAmount;
    private PaymentMethodEnum paymentMethod;
    private String remark;
}
