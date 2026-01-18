package io.boot.fast.api.government.model.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EnterpriseStandardRelationRes {

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty("企业名称")
    private String companyName;

    @ApiModelProperty("企业编码")
    private String companyCode;

    @ApiModelProperty("企业id")
    private Long companyId;

    @ApiModelProperty("计划实施日期")
    private LocalDateTime plannedImplementDate;

    @ApiModelProperty("是否关联")
    private Integer isRelated;

    @ApiModelProperty("备注")
    private String relationRemark;

    @ApiModelProperty("标准id")
    private Long standardId;

    @ApiModelProperty("标准编号")
    private String standardCode;

    @ApiModelProperty("标准名称")
    private String standardName;
}
