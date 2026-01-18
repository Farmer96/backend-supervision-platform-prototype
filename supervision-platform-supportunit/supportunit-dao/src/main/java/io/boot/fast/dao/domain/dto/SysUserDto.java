package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("系统用户提交参数")
public class SysUserDto {

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("头像")
    private String avatar;

    @ApiModelProperty("用户名")
    private String nickName;

    @ApiModelProperty("登录账号")
    private String userName;

    @ApiModelProperty("开始时间")
    private String beginTime;

    @ApiModelProperty("结束时间")
    private String endTime;

    @ApiModelProperty("0正常 1停用")
    private String status;

    @ApiModelProperty("部门ID")
    private Long deptId;

    @ApiModelProperty("手机号")
    private String phonenumber;

    @ApiModelProperty("角色ID")
    private Long roleId;

    @ApiModelProperty("企业ID")
    private Long companyId;

    @ApiModelProperty("是否是admin 1 是 0 不是")
    private Integer isAdmin;

    @ApiModelProperty("是否是超管 1 是 0 不是")
    private Integer isSuper;
}
