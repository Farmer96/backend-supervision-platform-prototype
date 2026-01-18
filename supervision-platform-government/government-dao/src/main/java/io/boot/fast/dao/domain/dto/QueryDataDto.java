package io.boot.fast.dao.domain.dto;

import lombok.Data;

/**
 * 查询参数
 */
@Data
public class QueryDataDto {
    /**
     * 标识
     */
    private String key;
    /**
     * 值1
     */
    private String valueOne;

    /**
     * 值2
     */
    private String valueTwo;
}
