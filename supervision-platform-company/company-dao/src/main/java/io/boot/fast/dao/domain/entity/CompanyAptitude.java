package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import io.boot.fast.api.government.model.res.FlowProcessVoRes;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.util.Date;

/**
 * @author qq
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "company_aptitude")
public class CompanyAptitude extends BaseEntity {

    @ApiModelProperty("企业ID")
    private Long companyId;

    @ApiModelProperty("企业code")
    private String companyCode;

    /**
     * 资质类型 字典 {@link io.boot.fast.common.constant.DictTypeConstants#APTITUDE_TYPE}
     */
    @ApiModelProperty("资质类型 字典aptitude_type")
    private String aptitudeType;

    /**
     * 资质文件名称
     */
    @ApiModelProperty("资质文件名称")
    private String aptitudeFileName;

    @ApiModelProperty("资质编码")
    private String aptitudeCode;

    /**
     * 资质文件类型
     */
    @ApiModelProperty("资质文件类型")
    private String aptitudeFileType;

    /**
     * 资质文件地址
     */
    @ApiModelProperty("资质文件地址")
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
    private Date aptitudeStartTime;
    /**
     * 资质有效期止
     */
    @ApiModelProperty("资质有效期止")
    private Date aptitudeEndTime;

    /**
     * 是否上报 字典 {@link io.boot.fast.common.constant.DictTypeConstants#APTITUDE_REPORT_STATUS}
     */
    @ApiModelProperty("是否上报 字典aptitude_report_status")
    private String aptitudeReportStatus;

    @ApiModelProperty("上报时间")
    private Date aptitudeReportTime;


    @ApiModelProperty("审批时间")
    private Date approvalTime;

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
