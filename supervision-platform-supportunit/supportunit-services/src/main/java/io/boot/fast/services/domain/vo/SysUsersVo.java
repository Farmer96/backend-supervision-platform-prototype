package io.boot.fast.services.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SysUsersVo {

    @ApiModelProperty("用户id")
    Long userId;

    @ApiModelProperty("用户登录名")
    String userName;

    @ApiModelProperty("用户昵称")
    String userNike;

    @ApiModelProperty("手机号码")
    String phonenumber;

    Long messageTemplateId;
}
