package io.boot.fast.services.domain.vo.event;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author qq
 */
@Data
public class EventListVo {
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("任务名称")
    private String taskName;
    @ApiModelProperty("任务编码")
    private String taskCode;
    @ApiModelProperty("任务类型，字典task_type")
    private String taskType;
    @ApiModelProperty("任务类型文本")
    private String taskTypeText;
    @ApiModelProperty("任务环节,字典business_type")
    private String businessType;
    @ApiModelProperty("任务环节文本")
    private String businessTypeText;
    @ApiModelProperty("车辆设备")
    private String vin;
    @ApiModelProperty("数据类型,字典task_file_type")
    private String dataType;
    @ApiModelProperty("数据类型文本")
    private String dataTypeText;
    @ApiModelProperty("异常时间")
    private LocalDateTime createTime;
    @ApiModelProperty("上报状态,字典event_report_status")
    private String reportStatus;
    @ApiModelProperty("上报状态文本")
    private String reportStatusText;
    @ApiModelProperty("异常状态,字典event_status")
    private String status;
    @ApiModelProperty("异常状态文本")
    private String statusText;
    @ApiModelProperty(value = "异常码，字典task_data_validation")
    private String errorCode;
    @ApiModelProperty(value = "异常原因")
    private String errorText;
    @ApiModelProperty(value = "申述状态，字典event_appeal_status")
    private String appealStatus;
    @ApiModelProperty(value = "申述状态文本")
    private String appealStatusText;
    @ApiModelProperty(value = "安全类别，字典task_log_error_type")
    private String errorTypeCode;
    @ApiModelProperty(value = "安全类别文本")
    private String errorTypeText;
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
    @ApiModelProperty("风险等级")
    private Integer priorityLevel;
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

    @ApiModelProperty(value = "审批时间")
    private LocalDateTime approvalTime;

    @ApiModelProperty(value = "异常信息详情列表")
    private List<TaskErrorInfoRes> taskErrorInfoResList;

}
