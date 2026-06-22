package com.zbc.service.backstage.aggregation.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataStatisticsVO {

    /**
     * 累计金额（元）
     */
    private Double accumulatedAmount;

    /**
     * 本月金额（元）
     */
    private Double amountOfThisMonth;

    /**
     * 与昨天相比（元）
     */
    private Double compareWithYesterday;

    /**
     * 总分销数量
     */
    private Long totalsChannelAmount;

    /**
     * 有效分销数量
     */
    private Long enableChannelAmount;
}
