package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author qq
 */
@Data
public class EventListDto {
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("企业类型,字典company_type")
    private String companyType;
    @ApiModelProperty("企业名称")
    private String companyName;
    @ApiModelProperty("任务名称")
    private String taskName;
    @ApiModelProperty("任务编码")
    private String taskCode;
    @ApiModelProperty("任务类型，字典task_type")
    private String taskType;
    @ApiModelProperty("任务环节,字典business_type")
    private String businessType;
    @ApiModelProperty("任务状态,字典task_status")
    private String taskStatus;
    @ApiModelProperty("申诉状态,字典event_appeal_status")
    private String appealStatus;
    @ApiModelProperty(value = "异常码，字典task_data_validation")
    private String errorCode;
    @ApiModelProperty(value = "异常原因")
    private String errorText;
    @ApiModelProperty("风险等级")
    private Integer priorityLevel;
    @ApiModelProperty(value = "申诉回执(退回原因)")
    private String appealRemark;
    @ApiModelProperty("异常时间")
    private LocalDateTime createTime;
    @ApiModelProperty("企业ID")
    private Long companyId;
    @ApiModelProperty(value = "异常编码 ")
    private String exceptionCode;
    @ApiModelProperty(value = "异常类型")
    private String exceptionCategory;
    @ApiModelProperty(value = "审批时间")
    private LocalDateTime approvalTime;
    @ApiModelProperty("流程ID")
    private Long flowProcessId;
}
