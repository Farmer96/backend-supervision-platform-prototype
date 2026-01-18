package io.boot.fast.api.government.model.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskErrorFeedbackRes {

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

    @ApiModelProperty("企业名称")
    private String companyName;

    /**
     * 业务编号
     */
    @ApiModelProperty(value = "合规业务编号")
    private String businessCode;

    /**
     * 业务名称
     */
    @ApiModelProperty(value = "合规业务名称")
    private String businessName;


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

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "修改时间")
    private LocalDateTime updateTime;

    @ApiModelProperty(value = "任务名称")
    private String taskName;

    @ApiModelProperty(value = "任务编号")
    private String taskCode;

    @ApiModelProperty(value = "任务类型")
    private String taskType;

    @ApiModelProperty("任务环节文本")
    private String businessTypeText;

    @ApiModelProperty(value = "异常类型")
    private String errorTypeCodeText;

    @ApiModelProperty(value = "车辆VIN码")
    private String vin;

    @ApiModelProperty(value = "数据类型文本")
    private String dataTypeText;

    @ApiModelProperty(value = "异常事件")
    private String errorText;

}
