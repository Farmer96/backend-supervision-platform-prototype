package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "task_error_feedback")
public class TaskErrorFeedback extends BaseEntity {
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
    @ApiModelProperty("异常ID")
    private Long taskErrorId;

    @ApiModelProperty("企业id")
    private Long companyId;

    @ApiModelProperty("企业名称")
    private String companyName;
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
     * 流程处理状态
     */
    @ApiModelProperty("流程处理状态 0待处理 1处理中 2已完成")
    private Integer processStatus;

    /**
     * 报告是否已生成
     */
    @ApiModelProperty("报告是否已生成 0未生成 1已生成")
    private Integer reportStatus;

    @Override
    public String cacheFormat() {
        return null;
    }
}
