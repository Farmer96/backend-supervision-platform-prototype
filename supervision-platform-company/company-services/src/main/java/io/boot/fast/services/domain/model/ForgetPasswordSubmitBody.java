package io.boot.fast.services.domain.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ForgetPasswordSubmitBody {

    @ApiModelProperty(value = "用户名")
    private String username;
    @ApiModelProperty(value = "手机号/邮箱")
    private String phone;
    @ApiModelProperty(value = "验证码")
    private String code;
    @ApiModelProperty(value = "密码")
    private String password;
    @ApiModelProperty(value = "确认密码")
    private String passwordConfirm;
}
