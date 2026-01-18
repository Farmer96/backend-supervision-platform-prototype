package io.boot.fast.services.domain.vo.supervision;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 监管列表
 *
 * @author qq
 */
@Data
public class ListSupervisionGroupByVo {
    @ApiModelProperty("表的ID")
    private Long tableid;
    @ApiModelProperty("地区")
    private String areaName;
    @ApiModelProperty("任务编码")
    private String TaskCode;
    @ApiModelProperty("任务名称")
    private String taskName;
    @ApiModelProperty("业务环节")
    private String businessType;
    @ApiModelProperty("业务环节文本")
    private String businessTypeText;
    @ApiModelProperty("车辆vin码")
    private String vin;
    @ApiModelProperty("任务情况(异常次数)")
    private Integer taskExecute;
    @ApiModelProperty("执行时间")
    private LocalDateTime executeStartTime;
    @ApiModelProperty("结束时间")
    private LocalDateTime executeEndTime;
    @ApiModelProperty("总采集时长")
    private String totalUseTime;
    @ApiModelProperty("违规原因")
    private String reason;
    @ApiModelProperty(value = "安全类别，字典task_log_error_type")
    private String errorTypeCode;
    @ApiModelProperty(value = "安全类别文本")
    private String errorTypeText;
    @ApiModelProperty(value = "任务情况")
    private String taskStatus;
    @ApiModelProperty(value = "事件类型")
    private String eventType;
    @ApiModelProperty(value = "事件数量")
    private Integer recordCount;
    @ApiModelProperty(value = "任务状态")
    private Integer status;
    @ApiModelProperty(value = "处理异常数量")
    private Integer handleErrorCount;
    @ApiModelProperty(value = "采集数据大小")
    private Double taskDataSize;
}
