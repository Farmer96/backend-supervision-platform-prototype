package io.boot.fast.dao.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author qq
 */
@Data
public class AptitudeFlowListVo {

    @ApiModelProperty("资质id")
    private Long id;

    /**
     * 资质文件名称
     */
    @ApiModelProperty("资质文件名称")
    private String aptitudeFileName;
    /**
     * 资质文件地址
     */
    @ApiModelProperty("资质文件地址")
    private String aptitudeFileUrl;

    /**
     * 企业类型 字典 {@link io.boot.fast.common.constant.DictTypeConstants#COMPANY_TYPE}
     */
    @ApiModelProperty("企业类型,字典company_type")
    private String companyType;

    @ApiModelProperty("企业类型文本")
    private String companyTypeText;
    /**
     * 企业名称
     */
    @ApiModelProperty("企业名称")
    private String companyName;

    @ApiModelProperty("资质类型 字典aptitude_type")
    private String aptitudeType;

    @ApiModelProperty("资质类型文本")
    private String aptitudeTypeText;

    /**
     * 流程ID
     */
    @ApiModelProperty("流程ID")
    private Long flowProcessId;

    @ApiModelProperty("审核状态:字典:process_status")
    private Integer flowProcessStatus;

    @ApiModelProperty("审核状态文本")
    private String flowProcessStatusText;

    @ApiModelProperty("上报时间")
    private LocalDateTime createTime;

    @ApiModelProperty("审核备注")
    private String aptitudeApprovalRemark;


}
