package io.boot.fast.dao.domain.vo;
import io.swagger.annotations.ApiModelProperty;

import java.time.LocalDateTime;

public class TaskErrorFeedbackVo  {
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
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;
    /**
     * 任务编号
     */
    @ApiModelProperty("任务编号")
    private Long taskErrorId;

    @ApiModelProperty("企业id")
    private Long companyId;


    /**
     * 异常类型：企业问题、合规支持端问题
     */
    @ApiModelProperty("异常类型")
    private Integer exceptionType;


    /**
     * 反馈状态
     */
    @ApiModelProperty("反馈状态")
    private String feedbackStatus;

    /**
     * 问题优先级：1高、2中、3低
     */
    @ApiModelProperty("问题优先级")
    private Integer priorityLevel;

    /**
     *  当前节点
     */
    @ApiModelProperty("当前节点")
    private String currentNode;

    /**
     * 问题原因
     */
    @ApiModelProperty("问题原因")
    private String problemReason;

    /**
     * 评价状态
     */
    @ApiModelProperty("评价状态")
    private Integer evaluationStatus;


    /**
     * 附件名
     */
    @ApiModelProperty("附件名")
    private String fileName;

    /**
     * 附件地址
     */
    @ApiModelProperty("附件地址")
    private String fileUrl;

}
