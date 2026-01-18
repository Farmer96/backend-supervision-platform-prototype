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
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    private Long companyId;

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
     * 企业Code
     */
    @ApiModelProperty("企业Code")
    private String companyCode;

    /**
     * 企业资质名称
     */
    @ApiModelProperty("企业资质名称")
    private String qualificationName;


    /**
     * 企业合规状态
     */
    @ApiModelProperty("企业合规状态")
    private String companyStatus;

    /**
     * 企业合规状态
     */
    @ApiModelProperty("企业状态")
    private Integer status;

}
