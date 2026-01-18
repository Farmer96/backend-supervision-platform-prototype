package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.boot.fast.dao.domain.vo.workflow.FlowProcessVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

@ApiModel(description = "企业标准")
@Table(name = "enterprise_standard")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class EnterpriseStandard extends BaseEntity {
    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("标准编号")
    private String standardCode;

    @ApiModelProperty("标准名称")
    private String standardName;

    @ApiModelProperty("标准背景")
    private String standardBackground;

    @ApiModelProperty("标准分类")
    private Integer standardCategory;

    @ApiModelProperty("标准类型")
    private String standardType;

    @ApiModelProperty("发布单位")
    private String publishUnit;

    @ApiModelProperty("实施日期")
    private LocalDateTime implementDate;

    @ApiModelProperty("上报时间")
    private LocalDateTime reportTime;

    @ApiModelProperty("审核阶段")
    private Integer auditStage;

    @ApiModelProperty("审核状态")
    private Integer auditStatus;

    @ApiModelProperty("审核时间")
    private LocalDateTime auditTime;

    @ApiModelProperty("范围")
    private String scopeContent;

    @ApiModelProperty("技术要求")
    private String technicalRequirements;

    @ApiModelProperty("检验规则")
    private String inspectionRules;

    @ApiModelProperty("引用文件")
    private String referenceDocuments;

    @ApiModelProperty("附录")
    private String appendixContent;

    @ApiModelProperty("企业id")
    private Long companyId;

    @ApiModelProperty("企业名称")
    private String companyName;

    @ApiModelProperty("企业编码")
    private String companyCode;

    // 非数据库字段 - 用于前端显示
    @Transient
    @TableField(exist = false)
    @ApiModelProperty("标准分类名称")
    private String standardCategoryName;

    @Transient
    @TableField(exist = false)
    @ApiModelProperty("企业关联")
    private List<EnterpriseStandardRelation> relationList;


    /**
     * 当前节点
     */
    @ApiModelProperty("当前审批节点")
    @TableField(exist = false)
    @Transient
    private CurrentNodeVo currentNode;

    /**
     *
     * 流程ID
     */
    @ApiModelProperty(value = "流程ID")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Long processId;

    /**
     * 流程状态
     */
    @ApiModelProperty(value = "流程状态")
    private Integer processStatus;

    /**
     * 流程日志
     */
    @Transient
    @TableField(exist = false)
    @ApiModelProperty(value = "流程日志")
    private FlowProcessVo flowProcessVo;

    /**
     * 流程日志
     */
    @Transient
    @TableField(exist = false)
    @ApiModelProperty(value = "流程日志")
    private FlowProcessVo finalFlowProcessVo;

    @ApiModelProperty("终审流程ID,重新发起时调用")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Long finalProcessId;

    @ApiModelProperty("终审审核时间")
    private LocalDateTime finalAuditTime;

    /**
     * 退回时间
     */
    @ApiModelProperty("终审退回时间")
    private LocalDateTime finalReturnTime;

    /**
     * 退回原因
     */
    @ApiModelProperty("终审退回原因")
    private String finalReturnReason;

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

    @ApiModelProperty("历史审批")
    private String historyProcessId;

    /**
     * 流程日志
     */
    @Transient
    @TableField(exist = false)
    @ApiModelProperty(value = "是否关联")
    private Integer isRelated;

    @Transient
    @TableField(exist = false)
    @ApiModelProperty("计划实施日期")
    private LocalDateTime plannedImplementDate;

    @Override
    public String cacheFormat() {
        return "";
    }

    public void createBaseInfo() {
        this.setCreateTime(LocalDateTime.now());
    }

    public void updateBaseInfo() {
        this.setUpdateTime(LocalDateTime.now());
    }
}