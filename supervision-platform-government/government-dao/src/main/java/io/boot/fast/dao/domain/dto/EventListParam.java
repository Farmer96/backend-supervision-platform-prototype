package io.boot.fast.dao.domain.dto;

import io.boot.fast.common.domain.page.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * @author qq
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EventListParam extends PageRequest {
    @ApiModelProperty("企业类型，字典company_type")
    private String companyType;
    @ApiModelProperty("企业类型，字典company_type")
    private String companyName;
    @ApiModelProperty("任务类型，字典task_type")
    private String taskType;
    @ApiModelProperty("异常类型，字典task_error_code")
    private String taskErrorCode;
    @ApiModelProperty("异常原因")
    private String taskErrorText;
    @ApiModelProperty("任务环节,字典business_type")
    private String businessType;
    @ApiModelProperty("任务状态,字典task_status")
    private String taskStatus;
    @ApiModelProperty("申诉状态,字典event_appeal_status")
    private String appealStatus;
    @ApiModelProperty("开始时间")
    private LocalDateTime startTime;
    @ApiModelProperty("结束时间")
    private LocalDateTime endTime;
    @ApiModelProperty("企业ID")
    private Long complanyId;
    @ApiModelProperty(value = "异常编码 ")
    private String exceptionCode;
    @ApiModelProperty("任务编码")
    private String taskCode;
    @ApiModelProperty("风险等级")
    private String taskErrorLevel;
    @ApiModelProperty("异常归属类型")
    private String exceptionCategory;
    @ApiModelProperty(value = "问题优先级")
    private Integer priorityLevel;
}
