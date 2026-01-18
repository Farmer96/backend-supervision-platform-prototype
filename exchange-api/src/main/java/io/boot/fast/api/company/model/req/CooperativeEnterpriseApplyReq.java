package io.boot.fast.api.company.model.req;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author wzg
 */
@Data
public class CooperativeEnterpriseApplyReq {

    /**
     * 企业Id
     */
    @ApiModelProperty("企业Id")
    private Long companyId;

    /**
     * 企业Code
     */
    @ApiModelProperty("企业Code")
    private String cooperativeCompanyCode;

    @ApiModelProperty(value = "服务商ID")
    private Long serviceCompanyId;

    @ApiModelProperty(value = "服务商ID")
    private List<Long> serviceCompanyIds;

    @ApiModelProperty(value = "服务商名称")
    private String serviceCompanyName;

    /**
     * 企业合作申请状态
     */
    @ApiModelProperty("企业合作申请状态 0申请中 1已通过 2未通过")
    private Integer applyStatus;

    /**
     * 企业合作申请原因
     */
    @ApiModelProperty("企业合作申请原因")
    private String applyReason;

    /**
     * 企业合作申请时间
     */
    @ApiModelProperty("企业合作申请时间")
    private LocalDateTime applyTime;

    /**
     * 企业合作申请时间
     */
    @ApiModelProperty("企业合作申请开始时间")
    private LocalDateTime applyStartTime;


    /**
     * 企业合作申请时间
     */
    @ApiModelProperty("企业合作申请结束时间")
    private LocalDateTime applyEndTime;

    /**
     * 审批备注
     */
    @ApiModelProperty("审批备注")
    private String approvalRemarks;

    /**
     * 企业合作审批时间
     */
    @ApiModelProperty("企业合作审批时间")
    private LocalDateTime approvalTime;

    @ApiModelProperty(value = "分页页码")
    private Integer  pageNum;

    @ApiModelProperty(value = "分页数量")
    private Integer  pageSize;
}
