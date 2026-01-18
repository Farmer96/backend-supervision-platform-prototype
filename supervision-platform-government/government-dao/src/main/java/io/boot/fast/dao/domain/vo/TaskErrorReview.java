package io.boot.fast.dao.domain.vo;
import java.time.LocalDateTime;
import java.util.List;

import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.api.government.model.res.TaskErrorReviewLogRes;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TaskErrorReview {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 异常ID
     */
    @ApiModelProperty("异常ID")
    private Long taskErrorId;

    /**
     * 合作企业
     */
    @ApiModelProperty(value = "合作企业")
    private Integer companyId;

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
     * 审查状态
     */
    @ApiModelProperty(value = "审查状态 0：政府端分配  1：企业端整改  2：合规端整改")
    private Integer reviewStatus;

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

    @ApiModelProperty(value = "异常编码")
    private String errorCode;

    /**
     * 当前节点
     */
    @ApiModelProperty("当前审批节点")
    private CurrentNodeVo currentNode;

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


    @ApiModelProperty("问题类型 ")
    private Integer exceptionType;

    @ApiModelProperty(value = "任务子类编码")
    private String taskSonCode;

    /**
     * 业务处理状态
     * {@link io.boot.fast.common.enums.ErrorHandleStatus}
     */
    @ApiModelProperty("业务处理状态  102：待处理 101：处理中  100：已完成 103:整改中 104:已申诉")
    private Integer processStatus;


    @ApiModelProperty(value = "问题优先级")
    private Integer priorityLevel;

    @ApiModelProperty(value = "问题原因")
    private String problemReason;

    /**
     * 报告是否已生成
     */
    @ApiModelProperty("报告是否已生成 0未生成 1已生成")
    private Integer reportStatus;

    @ApiModelProperty(value = "异常发起方")
    private String errorSource;

    @ApiModelProperty(value = "当前处理人")
    private String currentHandler;

    @ApiModelProperty(value = "企业拒绝原因")
    private String rejectReason;

    @ApiModelProperty(value = "异常编码 ")
    private String exceptionCode;

    @ApiModelProperty(value = "异常归属")
    private String exceptionCategory;

    @ApiModelProperty(value = "异常时间 ")
    private LocalDateTime exceptionTime;

    /**
     * 日志列表
     */
    private List<TaskErrorReviewLogRes> reviewLogList;

    @ApiModelProperty(value = "异常信息详情列表")
    private List<TaskErrorInfoRes> taskErrorInfoResList;
}
