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
public class CompanyRegisterBody {

    @NotBlank(message = "企业名称不能为空")
    @ApiModelProperty(value = "企业名称")
    private String companyName;
    @ApiModelProperty(value = "企业类型")
    private String companyType;
    @NotBlank(message = "企业服务地址不能为空")
    @ApiModelProperty(value = "企业服务地址")
    private String companyUrl;
}
