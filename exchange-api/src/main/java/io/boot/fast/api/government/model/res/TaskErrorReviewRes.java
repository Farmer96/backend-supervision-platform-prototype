package io.boot.fast.api.government.model.res;

import io.swagger.annotations.ApiModelProperty;
import io.swagger.models.auth.In;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TaskErrorReviewRes {

    @ApiModelProperty(value = "问题类型")
    private Integer exceptionType;

    @ApiModelProperty(value = "问题优先级")
    private Integer priorityLevel;

    @ApiModelProperty(value = "问题原因")
    private String problemReason;

    @ApiModelProperty(value = "任务环节")
    private String businessType;
    @ApiModelProperty(value = "数据类型文本")
    private String dataType;

    /**
     * 业务处理状态
     *  {@link io.boot.fast.common.enums.ErrorHandleStatus}
     */
    @ApiModelProperty("业务处理状态  102：待处理 101：处理中  100：已完成 103:整改中 104:已申诉")
    private Integer processStatus;

    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "批量操作主键ID")
    private List<Long> ids;

    /**
     * 异常ID
     */
    @ApiModelProperty("异常ID")
    private Long taskErrorId;

    /**
     * 异常错误code
     */
    @ApiModelProperty("异常错误code")
    private String errorCode;

    /**
     * 合作企业
     */
    @ApiModelProperty(value = "合作企业")
    private Integer companyId;

    @ApiModelProperty("企业名称")
    private String companyName;

    @ApiModelProperty(value = "企业编码")
    private String companyCode;
    @ApiModelProperty(value = "服务企业ID")
    private Long serviceCompanyId;

    @ApiModelProperty(value = "服务名称")
    private String serviceCompanyName;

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
     * 异常问题
     */
    @ApiModelProperty(value = "异常问题")
    private String abnormalProblem;

    /**
     * 整改措施
     */
    @ApiModelProperty(value = "整改措施")
    private String correctiveMeasure;

    /**
     * 审查类型
     */
    @ApiModelProperty(value = "审查类型 字典review_type")
    private Integer reviewType;

    /**
     * 风险等级
     */
    @ApiModelProperty(value = "风险等级 字典risk_leve")
    private String riskLevel;

    /**
     * 审查时间
     */
    @ApiModelProperty(value = "审查时间")
    private LocalDateTime reviewTime;

    /**
     * 审查时间
     */
    @ApiModelProperty(value = "审查开始时间")
    private LocalDateTime reviewStartTime;

    /**
     * 审查时间
     */
    @ApiModelProperty(value = "审查结束时间")
    private LocalDateTime reviewEndTime;

    /**
     * 审查状态
     */
    @ApiModelProperty(value = "审查状态")
    private String reviewStatus;

    /**
     * 整改附件
     */
    @ApiModelProperty("整改附件")
    private String fileName;

    /**
     * 整改附件地址
     */
    @ApiModelProperty("整改附件地址")
    private String fileUrl;

    /**
     * 审查结果
     *
     */
    @ApiModelProperty(value = "审查结果 字典review_result")
    private String reviewResult;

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

    @ApiModelProperty("任务类型，字典task_type")
    private String taskType;
    @ApiModelProperty("任务类型文本")
    private String taskTypeText;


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

    /**
     * 流程ID
     */
    @ApiModelProperty(value = "流程ID")
    private Long taskProcessId;

    /**
     * 流程状态
     */
    @ApiModelProperty(value = "流程状态")
    private Integer taskProcessStatus;

    /**
     * 退回时间
     */
    @ApiModelProperty("退回时间")
    private LocalDateTime returnTime;

    /**
     * 退回原因
     */
    @ApiModelProperty("退回原因")
    private String returnReason;


    @ApiModelProperty(value = "异常发起方")
    private String errorSource;

    @ApiModelProperty(value = "当前处理人")
    private String  currentHandler;

    @ApiModelProperty(value = "企业拒绝原因")
    private String  rejectReason;

    @ApiModelProperty(value = "分页页码")
    private Integer  pageNum;

    @ApiModelProperty(value = "分页数量")
    private Integer  pageSize;

    @ApiModelProperty(value = "异常编码 ")
    private String exceptionCode;

    @ApiModelProperty(value = "异常时间 ")
    private LocalDateTime exceptionTime;

    @ApiModelProperty(value = "任务子类编码")
    private String taskSonCode;

    @ApiModelProperty(value = "异常归属")
    private String exceptionCategory;
    @ApiModelProperty(value = "开始时间")
    private LocalDateTime startTime;

    @ApiModelProperty(value = "结束时间")
    private LocalDateTime endTime;

    /**
     * 日志列表
     */
    private List<TaskErrorReviewLogRes> reviewLogList;

    @ApiModelProperty(value = "异常信息详情列表")
    private List<TaskErrorInfoRes> taskErrorInfoResList;

    @ApiModelProperty(value = "异常风险等级")
    private String taskErrorLevel;

    @ApiModelProperty(value = "异常类别")
    private String taskErrorCode;

}
