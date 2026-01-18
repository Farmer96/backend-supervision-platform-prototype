package io.boot.fast.api.government.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author qq
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyAptitudeBody implements Serializable {

    @NotBlank(message = "企业资质ID不能为空")
    @ApiModelProperty(value = "企业资质ID")
    private String dataId;

    /**
     * 资质类型
     */
    @ApiModelProperty(value = "资质类型")
    private String aptitudeType;

    @ApiModelProperty("资质编码")
    private String aptitudeCode;

    /**
     * 资质文件名称
     */
    @ApiModelProperty(value = "资质文件名称")
    private String aptitudeFileName;

    /**
     * 资质文件类型
     */
    @ApiModelProperty(value = "资质文件类型")
    private String aptitudeFileType;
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
     * 企业类型 字典 {@link io.boot.fast.common.constant.DictTypeConstants#COMPANY_TYPE}
     */
    private String companyType;

    /**
     * 资质文件地址
     */
    @ApiModelProperty(value = "资质文件地址")
    private String aptitudeFileUrl;

    @ApiModelProperty(value = "资质描述")
    private String aptitudeInfo;

    @ApiModelProperty(value = "资质有效期起")
    private String aptitudeStartTime;

    @ApiModelProperty(value = "资质有效期止")
    private String aptitudeEndTime;

    /**
     * 审核状态 字典 {@link io.boot.fast.common.constant.DictTypeConstants#APTITUDE_APPROVAL_STATUS}
     */
    @ApiModelProperty("审核状态，字典aptitude_approval_status")
    private String aptitudeApprovalStatus;

    @ApiModelProperty("审核时间")
    private LocalDateTime aptitudeApprovalTime;

    @ApiModelProperty("审核备注")
    private String aptitudeApprovalRemark;
}
