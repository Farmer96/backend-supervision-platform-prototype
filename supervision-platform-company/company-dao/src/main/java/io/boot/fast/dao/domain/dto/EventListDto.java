package io.boot.fast.dao.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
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
    @ApiModelProperty("任务类型，字典task_type")
    private String taskType;
    @ApiModelProperty("任务环节,字典business_type")
    private String businessType;
    @ApiModelProperty("8个环节数据类型")
    private String dataType;
    private String dataType2;
    private String dataType3;
    private String dataType4;
    private String dataType5;
    private String dataType6;
    private String dataType7;
    private String dataType8;
    @ApiModelProperty("上报状态,字典event_report_status")
    private String reportStatus;
    @ApiModelProperty("任务名称")
    private String taskName;
    @ApiModelProperty("任务编码")
    private String taskCode;
    @ApiModelProperty("车辆vin码")
    private String vin;
    @ApiModelProperty("异常状态,字典event_status")
    private String status;
    @ApiModelProperty("异常时间")
    private LocalDateTime createTime;
    @ApiModelProperty(value = "异常码，字典")
    private String errorCode;
    @ApiModelProperty(value = "异常信息")
    private String errorText;
    @ApiModelProperty(value = "申诉状态，字典event_appeal_status")
    private String appealStatus;
    @ApiModelProperty(value = "是否问题反馈")
    private Integer isFeedBack;
    @ApiModelProperty(value = "异常处理状态")
    private String processStatus;
    @ApiModelProperty(value = "异常编码 ")
    private String exceptionCode;
    @ApiModelProperty(value = "异常类型")
    private String exceptionCategory;
    @ApiModelProperty("企业ID")
    private Long companyId;

    @ApiModelProperty("企业名称")
    private String companyName;

    @ApiModelProperty("企业编码")
    private String companyCode;
    @ApiModelProperty(value = "申诉时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")  // 这里匹配你的字符串格式
    private LocalDateTime appealTime;

    @ApiModelProperty(value = "申诉描述")
    private String appealDesc;

    @ApiModelProperty(value = "申诉回执")
    private String appealRemark;
    @ApiModelProperty(value = "问题描述")
    private String problemDesc;
    @ApiModelProperty(value = "风险等级")
    private Integer priorityLevel;

    @ApiModelProperty(value = "异常码，字典task_data_validation")
    private String taskErrorCode;

    /**
     * 异常信息
     */
    @ApiModelProperty(value = "异常信息")
    private String taskErrorText;

    @ApiModelProperty(value = "反馈时间")
    private LocalDateTime feedbackTime;
    /**
     * 异常时间
     */
    @ApiModelProperty(value = "异常时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")  // 这里匹配你的字符串格式
    private LocalDateTime taskErrorTime;

    @ApiModelProperty(value = "审批时间")
    private LocalDateTime approvalTime;
}
