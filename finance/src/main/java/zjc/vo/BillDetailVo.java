package zjc.vo;

import lombok.Data;
import zjc.entity.Bill;
import zjc.entity.BillItem;

import java.util.List;
/*
收费单详情
 */
@Data
public class BillDetailVo {
    private Bill bill;
    private List<BillItem> items;
}
