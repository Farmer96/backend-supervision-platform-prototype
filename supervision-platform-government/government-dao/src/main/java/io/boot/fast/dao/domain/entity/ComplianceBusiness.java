package io.boot.fast.dao.domain.entity;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;

import io.boot.fast.dao.domain.vo.workflow.FlowProcessVo;
import org.apache.xmlbeans.impl.soap.Text;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import javax.validation.constraints.NotBlank;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.BusinessTechnologyDto;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.List;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.EqualsAndHashCode;

@ApiModel(description = "合规业务表")
@Table(name = "compliance_business")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class ComplianceBusiness extends BaseEntity implements Serializable{
    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 业务编号
     */
    @ApiModelProperty(value = "业务编号")
    private String businessCode;

    /**
     * 业务名称
     */
    @ApiModelProperty(value = "业务名称")
    private String businessName;

    /**
     * 履约开始时间
     */
    @ApiModelProperty(value = "履约开始时间")
    private LocalDateTime performanceStart;

    /**
     * 履约结束时间
     */
    @ApiModelProperty(value = "履约结束时间")
    private LocalDateTime performanceEnd;

    @ApiModelProperty(value = "服务商ID")
    private Long serviceCompanyId;

    @ApiModelProperty(value = "合作企业ID")
    private Long companyId;

    /**
     * 服务商名称
     */
    @ApiModelProperty(value = "服务商名称")
    private String serviceCompanyName;

    /**
     * 合作企业编码
     */
    @ApiModelProperty(value = "合作企业编码")
    private String complanyCode;

    /**
     * 合作企业名称
     */
    @ApiModelProperty(value = "合作企业名称")
    private String complanyName;

    /**
     * 合规性
     */
    @ApiModelProperty(value = "合规性")
    private String compliance;


    /**
     * 合规状态
     */
    @ApiModelProperty(value = "合规状态")
    private Integer complianceStatus;

    /**
     * 审批状态
     */
    @ApiModelProperty(value = "审批状态")
    private String status;


    /**
     * 服务费用
     */
    @ApiModelProperty(value = "服务费用")
    private Double serviceFee;


    /**
     * 说明
     */
    @ApiModelProperty(value = "说明")
    private String describe;

    /**
     * 附件
     */
    @ApiModelProperty(value = "附件")
    private String attach;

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
     * 任务开始时间
     */
    @ApiModelProperty(value = "任务开始时间")
    private LocalDateTime prostartTime;

    /*
     * 关联的技术列表
     */
    @ApiModelProperty("关联的技术列表")
    @TableField(exist = false)
    @Transient
    List<ComplianceTechnology> businessTechList;

    /**
     * 流程日志
     */
    @Transient
    @TableField(exist = false)
    @ApiModelProperty(value = "流程日志")
    private FlowProcessVo flowProcessVo;

    @Override
    public String cacheFormat() {
        return null;
    }
}
