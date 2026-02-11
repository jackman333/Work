package zjc.Vo;

import lombok.Data;

import java.util.List;

@Data
public class PageResult< T> {
    // 总条数
    private Long total;
    // 总页数
    private Integer pages;
    // 当前页数据
    private List<T> list;

    public PageResult(Long total, Integer pages, List<T> list) {
        this.total = total;
        this.pages = pages;
        this.list = list;
    }
}
