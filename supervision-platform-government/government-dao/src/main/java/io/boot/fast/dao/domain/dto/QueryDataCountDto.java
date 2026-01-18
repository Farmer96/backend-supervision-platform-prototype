package io.boot.fast.dao.domain.dto;

import lombok.Data;

/**
 * 查询参数
 */
@Data
public class QueryDataCountDto {
    /**
     * 标识
     */
    private Integer key;
    /**
     * 值1
     */
    private String valueOne;

    /**
     * 值2
     */
    private String valueTwo;
}
