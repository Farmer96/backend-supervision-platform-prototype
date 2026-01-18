package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.dao.domain.vo.workflow.FlowProcessVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.persistence.UniqueConstraint;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author wzg
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "company_training", uniqueConstraints = {
        @UniqueConstraint(name = "uidx_company_training_company_data", columnNames = {"companyCode","serviceCompanyId", "dataId"}),
})
public class CompanyTraining extends BaseEntity {

    /**
     * 合作企业id
     */
    private Long companyId;

    /**
     * 企业培训id
     */
    private String dataId;

    /**
     * 合作企业名称
     */
    @ApiModelProperty("合作企业名称")
    private String companyName;

    /**
     * 合作企业编码
     */
    @ApiModelProperty("合作企业编码")
    private String companyCode;

    @ApiModelProperty(value = "服务商ID")
    private Long serviceCompanyId;

    /**
     * 服务商名称
     */
    @ApiModelProperty(value = "服务商名称")
    private String serviceCompanyName;

    /**
     * 培训主题
     */
    @NotBlank(message = "培训主题不能为空")
    @ApiModelProperty(value = "培训主题")
    private String trainingTitle;

    /**
     * 培训编码
     */
    @ApiModelProperty(value = "培训编码")
    private String trainingCode;

    /**
     * 培训内容
     */
    @NotBlank(message = "培训内容不能为空")
    @ApiModelProperty(value = "培训内容")
    private String content;

    /**
     * 开始时间
     */
    @NotNull(message = "培训开始不能为空")
    @ApiModelProperty(value = "开始时间")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @NotNull(message = "培训结束不能为空")
    @ApiModelProperty(value = "结束时间")
    private LocalDateTime endTime;

    /**
     * 参与人数
     */
    @ApiModelProperty(value = "参与人数")
    @NotNull(message = "培训参与人数不能为空")
    private Integer participantCount ;

    /**
     * 审核状态 字典 {@link io.boot.fast.common.constant.DictTypeConstants#APTITUDE_APPROVAL_STATUS}
     */
    @ApiModelProperty("审核状态，字典aptitude_approval_status")
    private Integer approvalStatus;

    @ApiModelProperty("审核备注")
    private String approvalRemark;

    /**
     * 审批时间
     */
    @ApiModelProperty(value = "审批时间")
    private LocalDateTime approvalTime ;

    /**
     * 上报时间
     */
    @ApiModelProperty(value = "上报时间")
    private LocalDateTime reportTime ;

    /**
     * 是否上报 字典 {@link io.boot.fast.common.constant.DictTypeConstants#APTITUDE_REPORT_STATUS}
     */
    @ApiModelProperty("是否上报 字典aptitude_report_status")
    private Integer reportStatus;

    /**
     * 附件信息url
     */
    @ApiModelProperty(value = "附件信息url")
    private String attach ;

    /**
     * 流程ID
     */
    @ApiModelProperty("流程ID")
    private Long flowProcessId;

    /**
     * 流程状态
     * {@link io.boot.fast.common.enums.FlowProcessStatusEnum}
     * {@link io.boot.fast.common.constant.DictTypeConstants#PROCESS_STATUS}
     */
    @ApiModelProperty("流程状态:字典:process_status")
    private Integer flowProcessStatus;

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
