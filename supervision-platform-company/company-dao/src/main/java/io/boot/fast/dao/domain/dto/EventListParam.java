package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author qq
 */
@Data
public class EventListParam {
    @ApiModelProperty("任务编码")
    private String taskCode;
    @ApiModelProperty(value = "异常编码 ")
    private String exceptionCode;
    @ApiModelProperty("任务类型，字典task_type")
    private String taskType;
    @ApiModelProperty("异常类型，字典task_error_code")
    private String taskErrorCode;
    @ApiModelProperty("异常原因")
    private String taskErrorText;

    @ApiModelProperty("任务环节,字典business_type")
    private String businessType;
    @ApiModelProperty("数据类型,字典task_file_type")
    private String dataType;
    @ApiModelProperty("上报状态,字典event_report_status")
    private String reportStatus;
    @ApiModelProperty("车辆vin码")
    private String vin;
    @ApiModelProperty("开始时间")
    private LocalDateTime startTime;
    @ApiModelProperty("结束时间")
    private LocalDateTime endTime;
    @ApiModelProperty("流程处理状态")
    private String processStatus;
    @ApiModelProperty("申诉状态")
    private String appealStatus;
    @ApiModelProperty("风险等级")
    private String taskErrorLevel;
    @ApiModelProperty("企业名名称")
    private String companyName;
    @ApiModelProperty("反馈类型")
    private Integer isFeedBack;
    @ApiModelProperty("异常归属类型")
    private String exceptionCategory;
    private List<Long> ids;
    @ApiModelProperty(value = "企业ID")
    private Long companyId;

    @ApiModelProperty(value = "企业编码")
    private String companyCode;
    @ApiModelProperty(value = "服务企业ID")
    private Long serviceCompanyId;

    @ApiModelProperty(value = "服务名称")
    private String serviceCompanyName;

    @ApiModelProperty(value = "问题优先级")
    private Integer priorityLevel;
}
