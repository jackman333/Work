package zjc.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inventory")
public class InventoryController {
    /*
    新增库存批次
     */
    @RequestMapping("/add")
    public String add() {
        return "新增库存批次";
    }
}
