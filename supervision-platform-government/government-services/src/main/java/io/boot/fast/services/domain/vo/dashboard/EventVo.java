package io.boot.fast.services.domain.vo.dashboard;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author qq
 */
@Data
public class EventVo {
    /**
     * 内部数据库 ID
     */
    @ApiModelProperty("内部数据库 ID")
    private Long id;

    /**
     * 事件任务名称
     */
    @ApiModelProperty("事件任务名称")
    private String taskName;

    /**
     * 事件名称
     */
    @ApiModelProperty("事件名称")
    private String eventName;
    /**
     * 涉事企业名称
     */
    @ApiModelProperty("涉事企业名称")
    private String company;
    /**
     * 违规环节（采集 / 出境 等）
     */
    @ApiModelProperty("违规环节（采集 / 出境 等）")
    private String stage;
    /**
     * 违规原因说明
     */
    @ApiModelProperty("违规原因说明")
    private String reason;
    /**
     * 处理状态
     */
    @ApiModelProperty("处理状态文本")
    private String status;
    @ApiModelProperty("处理状态code（0 未处理 1:已处理）")
    private String statusCode;

}
