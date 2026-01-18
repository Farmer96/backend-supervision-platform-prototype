package io.boot.fast.api.government.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author qq
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompanyRegisterResult {

    @ApiModelProperty(value = "企业ID")
    private Long companyId;
    @ApiModelProperty(value = "企业code")
    private String companyCode;
    @ApiModelProperty(value = "企业名称")
    private String companyName;
    @ApiModelProperty(value = "企业key")
    private String accessKey;
    @ApiModelProperty(value = "企业secret")
    private String accessSecret;
}
