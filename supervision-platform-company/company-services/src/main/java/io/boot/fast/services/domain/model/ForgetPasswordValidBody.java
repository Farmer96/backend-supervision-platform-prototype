package io.boot.fast.services.domain.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ForgetPasswordValidBody {

    @ApiModelProperty(value = "用户名")
    private String username;
    @ApiModelProperty(value = "手机号/邮箱")
    private String phone;
    @ApiModelProperty(value = "验证码")
    private String code;
}
