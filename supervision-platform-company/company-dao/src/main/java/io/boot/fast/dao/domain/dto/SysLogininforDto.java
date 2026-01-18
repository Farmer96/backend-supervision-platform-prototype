package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("登录日志提交参数")
public class SysLogininforDto {

    @ApiModelProperty("登录用户名")
    private String userName;

    @ApiModelProperty("Ip地址")
    private String ipaddr;

    @ApiModelProperty("状态")
    private String status;

    @ApiModelProperty("开始时间")
    private String beginTime;

    @ApiModelProperty("结束时间")
    private String endTime;
}
