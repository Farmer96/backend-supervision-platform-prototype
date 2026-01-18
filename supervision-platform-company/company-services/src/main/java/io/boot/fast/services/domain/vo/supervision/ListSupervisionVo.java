package io.boot.fast.services.domain.vo.supervision;

import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 监管列表
 *
 * @author qq
 */
@Data
public class ListSupervisionVo {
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
    @ApiModelProperty("处理时长秒")
    private String useTimesec;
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
    @ApiModelProperty(value = "任务状态")
    private Integer status;
    @ApiModelProperty(value = "异常信息详情列表")
    private List<TaskErrorInfoRes> taskErrorInfoResList;
}
