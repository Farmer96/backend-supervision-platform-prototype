package io.boot.fast.api.government.model.req;
import java.util.List;
import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ComplianceBusinessReq implements Serializable{
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 业务编号
     */
    @ApiModelProperty(value = "业务编号")
    private String businessCode;

    /**
     * 业务名称
     */
    @ApiModelProperty(value = "业务名称")
    private String businessName;

    /**
     * 履约开始时间
     */
    @ApiModelProperty(value = "履约开始时间")
    private LocalDateTime performanceStart;

    /**
     * 履约结束时间
     */
    @ApiModelProperty(value = "履约结束时间")
    private LocalDateTime performanceEnd;

    @ApiModelProperty(value = "服务商ID")
    private Long serviceCompanyId;

    @ApiModelProperty(value = "合作企业ID")
    private Long companyId;

    /**
     * 服务商名称
     */
    @ApiModelProperty(value = "服务商名称")
    private String serviceCompanyName;

    /**
     * 合作企业编码
     */
    @ApiModelProperty(value = "合作企业编码")
    private String complanyCode;

    /**
     * 合作企业名称
     */
    @ApiModelProperty(value = "合作企业名称")
    private String complanyName;

    /**
     * 合规性
     */
    @ApiModelProperty(value = "合规性")
    private String compliance;

    /**
     * 审批状态
     */
    @ApiModelProperty(value = "审批状态")
    private String status;


    /**
     * 服务费用
     */
    @ApiModelProperty(value = "服务费用")
    private Double serviceFee;


    /**
     * 说明
     */
    @ApiModelProperty(value = "说明")
    private String describe;

    /**
     * 附件
     */
    @ApiModelProperty(value = "附件")
    private String attach;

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
     * 任务开始时间
     */
    @ApiModelProperty(value = "任务开始时间")
    private LocalDateTime prostartTime;

    /*
     * 关联的技术列表
     */
    List<BusinessTechnologyReq> businessTechList;

    /**
     * 合规状态
     */
    @ApiModelProperty(value = "合规状态")
    private Integer complianceStatus;
}
