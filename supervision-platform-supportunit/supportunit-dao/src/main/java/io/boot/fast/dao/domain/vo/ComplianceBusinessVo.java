package io.boot.fast.dao.domain.vo;

import io.boot.fast.api.government.model.res.FlowProcessVoRes;
import io.boot.fast.dao.domain.entity.ComplianceTechnology;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ComplianceBusinessVo {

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
    @NotNull(message = "履约开始时间不能为空")
    @ApiModelProperty(value = "履约开始时间")
    private LocalDateTime performanceStart;

    /**
     * 履约状态
     */
    @ApiModelProperty(value = "履约状态 0 有效 1 失效")
    private Integer performanceStatus;

    /**
     * 履约结束时间
     */
    @NotNull(message = "履约结束时间不能为空")
    @ApiModelProperty(value = "履约结束时间")
    private LocalDateTime performanceEnd;

    /**
     * 合作企业编码
     */
    @NotBlank(message = "合作企业编码不能为空")
    @ApiModelProperty(value = "合作企业编码")
    private String complanyCode;

    @ApiModelProperty(value = "合作企业ID")
    private Long companyId;

    @ApiModelProperty(value = "服务商ID")
    private Long serviceCompanyId;

    /**
     * 服务商名称
     */
    @ApiModelProperty(value = "服务商名称")
    private String serviceCompanyName;


    /**
     * 合作企业名称
     */
    @NotBlank(message = "合作企业不能为空")
    @ApiModelProperty(value = "合作企业名称")
    private String complanyName;

    /**
     * 技术合规性
     */
    @ApiModelProperty(value = "技术合规性")
    private String compliance;


    /**
     * 业务合规性
     */
    @ApiModelProperty(value = "业务合规性")
    private String businessCompliance;

    /**
     * 合规状态{@link io.boot.fast.common.enums.ComplianceStatus}
     */
    @ApiModelProperty(value = "合规状态 100 合规 101 异常")
    private Integer complianceStatus;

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
     * 失败原因
     */
    @ApiModelProperty(value = "失败原因")
    private String returnReason;

    /*
     * 关联的技术列表
     */
    @ApiModelProperty(value = "关联的技术列表")
    List<ComplianceTechnology> businessTechList;

    /**
     * 流程日志
     */
    @ApiModelProperty(value = "流程日志")
    private FlowProcessVoRes flowProcessVo;

}
