package zjc.dto;

import lombok.Data;

import java.util.List;

@Data
public class CreateTestSheetDto {
    private String consultationNo;
    private List<ItemList> items;

    @Data
    public static class ItemList {
        private String itemCode;
        private Integer quantity;
    }
}
