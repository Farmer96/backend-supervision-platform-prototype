package io.boot.fast.services.domain.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ForgetPasswordSmsBody {

    @ApiModelProperty(value = "用户名")
    private String username;
    @ApiModelProperty(value = "手机号/邮箱")
    private String phone;
    @ApiModelProperty(value = "图形验证码")
    private String code;
    @ApiModelProperty(value = "图形验证码唯一标识")
    private String uuid;
}
