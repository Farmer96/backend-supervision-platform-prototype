package io.boot.fast.dao.domain.entity;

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

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@ApiModel(description = "企业技术")
@Table(name = "enterprise_technology")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class EnterpriseTechnology extends BaseEntity {
    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("技术编号")
    private String technologyCode;

    @ApiModelProperty("证书编号")
    private String certCode;

    @ApiModelProperty("技术名称")
    private String techName;

    @ApiModelProperty("类型")
    private String techType;

    @ApiModelProperty("类型名称")
    private String techTypeName;

    @ApiModelProperty("技术证书")
    @Column(columnDefinition = "text")
    private String techCertificate;

    @ApiModelProperty("技术文件")
    private String techFile;

    @ApiModelProperty("上报状态")
    private Integer reportStatus;

    @ApiModelProperty("审核状态")
    private Integer auditStatus;

    @ApiModelProperty("审核时间")
    private LocalDateTime auditTime;

    @ApiModelProperty("上报时间")
    private LocalDateTime reportTime;

    @ApiModelProperty("企业id")
    private Long companyId;

    @ApiModelProperty("企业名称")
    private String companyName;

    @ApiModelProperty("企业编码")
    private String companyCode;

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
     * 退回时间
     */
    @ApiModelProperty("退回时间")
    private LocalDateTime returnTime;
    /**
     * 退回原因
     */
    @ApiModelProperty("退回原因")
    private String returnReason;

    @ApiModelProperty("开始时间")
    @TableField(exist = false)
    @Transient
    private LocalDateTime queryStartTime;

    @ApiModelProperty("结束时间")
    @TableField(exist = false)
    @Transient
    private LocalDateTime queryEndTime;

    @ApiModelProperty("审核开始时间")
    @TableField(exist = false)
    @Transient
    private LocalDateTime approvalTimeStart;

    @ApiModelProperty("审核结束时间")
    @TableField(exist = false)
    @Transient
    private LocalDateTime approvalTimeEnd;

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