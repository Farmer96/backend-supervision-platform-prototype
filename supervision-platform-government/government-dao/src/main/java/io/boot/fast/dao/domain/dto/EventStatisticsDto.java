package io.boot.fast.dao.domain.dto;

import lombok.Data;

/**
 * @author qq
 */
@Data
public class EventStatisticsDto {
    /**
     * 月份
     */
    private String item;
    /**
     * 异常个数
     */
    private Integer total;
    /**
     * 申述个数
     */
    private Integer appealed;
    /**
     * 处理个数
     */
    private Integer processed;
}
