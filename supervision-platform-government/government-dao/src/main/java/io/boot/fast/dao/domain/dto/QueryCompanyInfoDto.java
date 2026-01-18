package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 查询企业参数
 */
@ApiModel("查询企业参数")
@Data
public class QueryCompanyInfoDto {

    /**
     * 企业类型,字典company_type
     */
    @ApiModelProperty("企业类型,字典company_type")
    private String companyType;
    /**
     * 企业名称
     */
    @ApiModelProperty("企业名称")
    private String companyName;

    /**
     * 企业名称
     */
    @ApiModelProperty("企业Code")
    private String companyCode;

    /**
     * 企业名称
     */
    @ApiModelProperty("企业ID")
    private Long companyId;

}
