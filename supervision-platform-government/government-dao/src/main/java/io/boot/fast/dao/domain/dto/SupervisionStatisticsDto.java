package io.boot.fast.dao.domain.dto;

import lombok.Data;

/**
 * @author qq
 */
@Data
public class SupervisionStatisticsDto {
    /**
     * 年份
     */
    private String item;
    /**
     * 违规个数
     */
    private Integer noncompliance;
    /**
     * 总个数
     */
    private Integer total;
}
