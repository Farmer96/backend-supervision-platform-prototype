package io.boot.fast.dao.domain.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 围栏面积区域统计
 */
@Data
public class FenceAreaCountDto {
    /**
     * 区域
     */
    private String areaName;
    /**
     * 面积总和
     */
    private BigDecimal fenceAreaSum;
    /**
     * 面积数量统计
     */
    private Integer fenceAreaCount;
    /**
     * 状态，围栏状态:wl_status
     */
    private Integer fenceStatus;
    /**
     * 围栏里程
     */
    private BigDecimal fenceMileageSum;
}
