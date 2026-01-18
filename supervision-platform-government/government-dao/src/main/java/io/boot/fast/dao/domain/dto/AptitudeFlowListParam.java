package io.boot.fast.dao.domain.dto;

import io.boot.fast.common.domain.page.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class AptitudeFlowListParam extends PageRequest {
    /**
     * 企业类型
     */
    @ApiModelProperty("企业类型,字典company_type")
    private String companyType;
    /**
     * 企业名称
     */
    @ApiModelProperty("企业名称")
    private String companyName;


    /**
     * 资质编码
     */
    @ApiModelProperty("资质编码")
    private String aptitudeCode;

    /**
     * 资质类型
     */
    @ApiModelProperty( "资质类型，字典aptitude_type")
    private String aptitudeType;
    /**
     * 流程状态
     */
    @ApiModelProperty(value = "流程状态")
    private Integer flowProcessStatus;

    /**
     * 开始时间,格式:yyyy-MM-dd HH:mm:ss
     */
    @ApiModelProperty("开始时间,格式:yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * 结束时间,格式:yyyy-MM-dd HH:mm:ss
     */
    @ApiModelProperty("结束时间,格式:yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;


    /**
     * 开始时间,格式:yyyy-MM-dd HH:mm:ss
     */
    @ApiModelProperty("审批开始时间,格式:yyyy-MM-dd HH:mm:ss")
    private LocalDateTime approvalTimeStart;

    /**
     * 结束时间,格式:yyyy-MM-dd HH:mm:ss
     */
    @ApiModelProperty("审批结束时间,格式:yyyy-MM-dd HH:mm:ss")
    private LocalDateTime approvalTimeEnd;
}
