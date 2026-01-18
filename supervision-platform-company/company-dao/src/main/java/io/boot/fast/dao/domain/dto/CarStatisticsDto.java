package io.boot.fast.dao.domain.dto;

import lombok.Data;

/**
 * 统计车辆数据
 */
@Data
public class CarStatisticsDto {
    /**
     * 合规状态,0:不合规,1:合规
     */
    private Integer status;
    /**
     * 车辆数量
     */
    private Integer carCount;
}
