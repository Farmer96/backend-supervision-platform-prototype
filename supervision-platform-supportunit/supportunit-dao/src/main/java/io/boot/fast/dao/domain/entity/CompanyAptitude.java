package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.api.government.model.res.FlowProcessVoRes;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.time.LocalDateTime;


@ApiModel(description = "企业资质表")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "company_aptitude")
public class CompanyAptitude extends BaseEntity implements Serializable{

    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 资质类型 字典 {@link io.boot.fast.common.constant.DictTypeConstants#APTITUDE_TYPE}
     */
    @ApiModelProperty("资质类型 字典aptitude_type")
    private String aptitudeType;

    /**
     * 资质文件名称
     */
    @ApiModelProperty("资质文件名称")
    @NotBlank(message ="资质文件名称不能为空")
    private String aptitudeFileName;

    /**
     * 资质编码
     */
    @ApiModelProperty("资质编码")
    private String aptitudeCode;

    /**
     * 资质文件类型
     */
    @ApiModelProperty("资质文件类型")
    private String aptitudeFileType;

    /**
     * 企业Id
     */
    @ApiModelProperty("企业Id")
    private Long companyId;

    /**
     * 企业名称
     */
    @ApiModelProperty("企业名称")
    private String companyName;

    /**
     * 企业编码
     */
    @ApiModelProperty("企业编码")
    private String companyCode;

    /**
     * 资质文件地址
     */
    @ApiModelProperty("资质文件地址")
    @NotBlank(message ="资质文件地址不能为空")
    private String aptitudeFileUrl;
    /**
     * 资质描述
     */
    @ApiModelProperty("资质描述")
    private String aptitudeInfo;
    /**
     * 资质有效期起
     */
    @ApiModelProperty("资质有效期起")
    private LocalDateTime aptitudeStartTime;
    /**
     * 资质有效期止
     */
    @ApiModelProperty("资质有效期止")
    private LocalDateTime aptitudeEndTime;

    /**
     * 是否上报 字典 {@link io.boot.fast.common.constant.DictTypeConstants#APTITUDE_REPORT_STATUS}
     */
    @ApiModelProperty("是否上报 字典aptitude_report_status")
    private String aptitudeReportStatus;


    @ApiModelProperty("上报时间")
    private LocalDateTime aptitudeReportTime;

    @ApiModelProperty("审核时间")
    private LocalDateTime approvalTime;

    /**
     * 审核状态 字典 {@link io.boot.fast.common.constant.DictTypeConstants#APTITUDE_APPROVAL_STATUS}
     */
    @ApiModelProperty("审核状态，字典aptitude_approval_status")
    private String aptitudeApprovalStatus;

    @ApiModelProperty("审核备注")
    private String aptitudeApprovalRemark;

    /**
     * 流程ID
     */
    @ApiModelProperty(value = "流程ID")
    private Long processId;

    /**
     * 流程状态
     */
    @ApiModelProperty(value = "流程状态")
    private Integer processStatus;

    /*
     * 失败原因
     */
    @ApiModelProperty(value = "失败原因")
    private String returnReason;

    /**
     * 任务开始时间
     */
    @ApiModelProperty(value = "任务开始时间")
    private LocalDateTime prostartTime;

    /**
     * 上报开始时间
     */
    @Transient
    @TableField(exist = false)
    @ApiModelProperty("上报开始时间")
    private LocalDateTime startAptitudeReportTime;

    /**
     * 上报结束时间
     */
    @ApiModelProperty("上报结束时间")
    @Transient
    @TableField(exist = false)
    private LocalDateTime endAptitudeReportTime;

    /**
     * 流程日志
     */
    @Transient
    @TableField(exist = false)
    @ApiModelProperty(value = "流程日志")
    private FlowProcessVoRes flowProcessVo;

    @Override
    public String cacheFormat() {
        return null;
    }
}
