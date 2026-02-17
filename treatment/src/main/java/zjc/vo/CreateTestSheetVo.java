package zjc.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateTestSheetVo {
    private Long sheetId;
    private String sheetNo;
    private String primaryCategory;
    private String primaryCategoryName;
    private BigDecimal totalAmount;
    private List<ItemDetails> items;

    @Data
    public static class ItemDetails {
        private String itemCode;
        private String itemName;
        private String categoryCode;
        private BigDecimal unitPrice;
        private Integer quantity;
        private BigDecimal subtotal;
    }
}
