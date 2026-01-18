package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * 统计数据
 */
@ApiModel("统计数据")
@Data
public class StatisticsDataDto {
    /**
     * 标识
     */
    private String key;
    /**
     * 统计值1
     */
    private String valueOne;
    /**
     * 统计值2
     */
    private String valueTwo;
}
