package io.boot.fast.dao.domain.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Transient;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author qq
 */
@Data
public class CompanyAptitudeDto {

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
     * 流程状态
     */
    @ApiModelProperty(value = "流程状态")
    private Integer processStatus;
}
