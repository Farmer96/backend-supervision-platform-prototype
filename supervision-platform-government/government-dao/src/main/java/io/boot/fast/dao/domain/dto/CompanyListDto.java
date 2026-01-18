package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author qq
 */
@Data
public class CompanyListDto {
    @ApiModelProperty("企业类型，字典company_type")
    private String companyType;
    @ApiModelProperty("合作企业code")
    private String cooperativeCompanyCode;
    @ApiModelProperty("企业名称")
    private String companyName;
    @ApiModelProperty("企业Code")
    private String companyCode;
    @ApiModelProperty("企业资质情况，字典company_aptitude_status")
    private String aptitudeStatus;


}
