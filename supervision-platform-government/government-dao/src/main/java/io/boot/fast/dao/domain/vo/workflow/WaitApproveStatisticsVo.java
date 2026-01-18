package io.boot.fast.dao.domain.vo.workflow;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 等待审批统计
 */
@ApiModel("等待审批统计")
@Data
public class WaitApproveStatisticsVo {
    /**
     * 围栏统计条数
     */
    @ApiModelProperty("围栏统计条数")
    private Integer electronicFenceCount;
    /**
     * 任务统计条数
     */
    @ApiModelProperty("任务统计条数")
    private Integer taskCount;
    /**
     * 企业统计条数
     */
    @ApiModelProperty("企业统计条数")
    private Integer companyCount;

    /**
     * 合规技术统计条数
     */
    @ApiModelProperty("合规技术统计条数")
    private Integer techCount;

    /**
     * 合规业务统计条数
     */
    @ApiModelProperty("合规业务统计条数")
    private Integer bussinsCount;

    /**
     * 合规资质统计条数
     */
    @ApiModelProperty("合规资质统计条数")
    private Integer zzBussinsCount;

    /**
     * 企业技术统计条数
     */
    @ApiModelProperty("企业技术统计条数")
    private Integer qyjsCount;

    /**
     * 企业课题统计条数
     */
    @ApiModelProperty("企业课题统计条数")
    private Integer subjectCount;

    /**
     * 企业培训统计条数
     */
    @ApiModelProperty("企业培训统计条数")
    private Integer trainingCount;
}
