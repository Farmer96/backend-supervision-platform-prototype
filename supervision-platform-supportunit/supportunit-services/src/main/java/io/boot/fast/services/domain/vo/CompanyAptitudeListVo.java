package io.boot.fast.services.domain.vo;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * @author wzg
 */
@Data
public class CompanyAptitudeListVo {
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("资质类型码，字典aptitude_type")
    private String aptitudeType;
    @ApiModelProperty("资质文件名称")
    private String aptitudeFileName;
    @ApiModelProperty("资质类型")
    private String aptitudeTypeText;
    @ApiModelProperty("上报状态码，字典aptitude_report_status")
    private String aptitudeReportStatus;
    @ApiModelProperty("上报状态")
    private String aptitudeReportStatusText;
    @ApiModelProperty("审核状态码，字典aptitude_approval_status")
    private String aptitudeApprovalStatus;
    @ApiModelProperty("审核状态")
    private String aptitudeApprovalStatusText;
    @ApiModelProperty("审核备注")
    private String aptitudeApprovalRemark;
    @ApiModelProperty("审核时间")
    private LocalDateTime approvalTime;
    @ApiModelProperty("上报时间")
    private LocalDateTime aptitudeReportTime;
    @ApiModelProperty("资质文件类型")
    private String aptitudeFileType;
    @ApiModelProperty("资质文件地址")
    private String aptitudeFileUrl;
    @ApiModelProperty("资质描述")
    private String aptitudeInfo;
    /**
     * 资质编码
     */
    @ApiModelProperty("资质编码")
    private String aptitudeCode;

}
