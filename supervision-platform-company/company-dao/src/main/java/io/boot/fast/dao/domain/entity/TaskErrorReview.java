package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 异常数据审查表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "异常数据审查表")
@TableName(value = "task_error_review")
@Entity
public class TaskErrorReview extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID")
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    private Long id;

    /**
     * 任务编号
     */
    @ApiModelProperty("任务编号")
    private Long taskErrorId;


    @ApiModelProperty("问题类型 ")
    private Integer exceptionType;
    /**
     * 合作企业
     */
    @ApiModelProperty(value = "合作企业")
    private Long companyId;

    /**
     * 合作企业
     */
    @ApiModelProperty(value = "合作企业")
    private String companyName;

    /**
     * 服务商ID
     */
    @ApiModelProperty(value = "服务商ID")
    private Long serviceCompanyId;

    /**
     * 服务商名称
     */
    @ApiModelProperty(value = "服务商名称")
    private String serviceCompanyName;


    @ApiModelProperty(value = "任务子类编码")
    private String taskSonCode;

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
    @ApiModelProperty(value = "审查类型 1 企业问题 2合规问题")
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
     * {@link io.boot.fast.common.enums.ReviewStatusEnum}
     */
    @ApiModelProperty(value = "审查状态")
    private Integer reviewStatus;

    /**
     * 业务处理状态
     * {@link io.boot.fast.common.enums.ErrorHandleStatus}
     */
    @ApiModelProperty("业务处理状态  102：待处理 101：处理中  100：已完成 103:整改中 104:已申诉")
    private Integer processStatus;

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
    @ApiModelProperty(value = "审查结果")
    private String reviewResult;

    /**
     * 流程ID
     */
    @ApiModelProperty(value = "流程ID")
    private Long taskProcessId;

    /**
     * 审批流程状态
     */
    @ApiModelProperty(value = "审批流程状态")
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

    @ApiModelProperty(value = "异常来源")
    private Integer errorSourceType;

    @ApiModelProperty("异常ids")
    @TableField(exist = false)
    @Transient
    private List<Long> ids;


    @Override
    public String cacheFormat() {
        return null;
    }
}