package io.boot.fast.dao.domain.vo.workflow;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 每月工作流审批数据
 */
@Data
public class MonthFlowApproveVo {
    /**
     * 月份
     */
    @ApiModelProperty("月份")
    private Integer month;

    /**
     * 统计数据
     */
    @ApiModelProperty("统计数据")
    private WaitApproveStatisticsVo waitApproveStatisticsVo;
}
