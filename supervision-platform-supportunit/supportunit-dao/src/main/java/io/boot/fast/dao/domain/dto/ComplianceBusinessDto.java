package io.boot.fast.dao.domain.dto;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ComplianceBusinessDto {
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

    /**
     * 合作企业编码
     */
    @ApiModelProperty(value = "合作企业编码")
    private String complanyCode;

    @ApiModelProperty(value = "服务商ID")
    private Long serviceCompanyId;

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
     * 履约状态
     */
    @ApiModelProperty(value = "履约状态 0 正常 1 到期")
    private Integer performanceStatus;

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
     * 合规状态{@link io.boot.fast.common.enums.ComplianceStatus}
     */
    @ApiModelProperty(value = "合规状态 100 正常 101 异常")
    private Integer complianceStatus;

    /**
     * 任务开始时间
     */
    @ApiModelProperty(value = "任务开始时间")
    private LocalDateTime prostartTime;

    /**
     * 关联技术表
     */
    @ApiModelProperty("关联技术表")
    List<BusinessTechnologyDto> businessTechList;
}
