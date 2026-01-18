package io.boot.fast.services.domain.vo.company;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author qq
 */
@Data
public class CompanyAptitudeListVo {
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("资质类型码，字典aptitude_type")
    private String aptitudeType;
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
    @ApiModelProperty("上报时间")
    private Date aptitudeReportTime;
    @ApiModelProperty("上报时间")
    private Date approvalTime;
    @ApiModelProperty("资质文件类型")
    private String aptitudeFileType;
    @ApiModelProperty("资质文件地址")
    private String aptitudeFileUrl;
    @ApiModelProperty("资质文件描述")
    private String aptitudeInfo;
    @ApiModelProperty("资质编号")
    private String aptitudeCode;
    @ApiModelProperty("资质文件名称")
    private String aptitudeFileName;
}
