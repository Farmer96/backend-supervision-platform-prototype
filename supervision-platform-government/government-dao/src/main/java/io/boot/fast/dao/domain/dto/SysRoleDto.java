package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("角色日志提交参数")
public class SysRoleDto {

    @ApiModelProperty("角色Id")
    private Long roleId;
    @ApiModelProperty("角色名称")
    private String roleName;
    @ApiModelProperty("状态")
    private String status;
    @ApiModelProperty("角色关键字")
    private String roleKey;


    @ApiModelProperty("开始时间")
    private String beginTime;

    @ApiModelProperty("结束时间")
    private String endTime;

    private String remark;
    private Long creatorId;
    private String creator;
    private String createTime;
}
