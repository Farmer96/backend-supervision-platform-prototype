package io.boot.fast.dao.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 任务报表统计
 */
@Data
public class TaskDataStatisticsVo {
    /**
     * 采集总里程
     */
    @ApiModelProperty("采集总里程")
    private Integer sumMileage;
    /**
     * 围栏使用的数量
     */
    @ApiModelProperty("围栏使用的数量")
    private Integer fenceUsageCount;
    /**
     * 围栏未使用的数量
     */
    @ApiModelProperty("围栏未使用的数量")
    private Integer fenceNotUsageCount;
    /**
     * 围栏完成率
     */
    @ApiModelProperty("围栏完成率")
    private BigDecimal fenceUsageRatio;
    /**
     * 进行状态的任务数量
     */
    @ApiModelProperty("进行状态的任务数量")
    private Integer performedTaskCount;
    /**
     * 中断的任务数量
     */
    @ApiModelProperty("中断的任务数量")
    private Integer pauseTaskCount;
    /**
     * 任务总数量
     */
    @ApiModelProperty("任务总数量")
    private Integer taskCount;
}
