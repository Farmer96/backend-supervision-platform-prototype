package io.boot.fast.api.company.model.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;


@Data
public class EnterpriseTechnologyReq {

    @ApiModelProperty("技术编号")
    private String technologyCode;

    @ApiModelProperty("证书编号")
    private String certCode;

    @ApiModelProperty("技术名称")
    private String techName;

    @ApiModelProperty("类型")
    private String techType;

    @ApiModelProperty("类型名称")
    private String techTypeName;

    @ApiModelProperty("技术证书")
    private String techCertificate;

    @ApiModelProperty("技术文件")
    private String techFile;

    @ApiModelProperty("上报状态")
    private Integer reportStatus;

    @ApiModelProperty("审核状态")
    private Integer auditStatus;

    @ApiModelProperty("审核时间")
    private LocalDateTime auditTime;

    @ApiModelProperty("上报时间")
    private LocalDateTime reportTime;

    @ApiModelProperty("企业id")
    private Long companyId;

    @ApiModelProperty("企业名称")
    private String companyName;

    @ApiModelProperty("企业编码")
    private String companyCode;

    @ApiModelProperty("流程ID,重新发起时调用")
    private Long processId;

    /**
     * 流程状态
     */
    @ApiModelProperty(value = "流程状态")
    private Integer processStatus;

    /**
     * 退回时间
     */
    @ApiModelProperty("退回时间")
    private LocalDateTime returnTime;
    /**
     * 退回原因
     */
    @ApiModelProperty("退回原因")
    private String returnReason;

    private Long creatorId;

    private String creator;

    private LocalDateTime createTime;

    private Long updaterId;

    private String updater;

    private LocalDateTime updateTime;
}

