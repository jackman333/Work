package zjc.vo;

import lombok.Data;

import java.util.List;
/*
预警统计VO
 */
@Data
public class AlertStatsVo {

    private Integer zeroStockCount;

    private Integer lowStockCount;

    private Integer expiredCount;

    private Integer totalPendingCount;
}
