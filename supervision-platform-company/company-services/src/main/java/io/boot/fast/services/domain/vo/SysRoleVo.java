package io.boot.fast.services.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SysRoleVo {
    @ApiModelProperty("角色Id")
    Long roleId;
    @ApiModelProperty("角色名称")
    String roleName;

    Long messageTemplateId;

    String remark;
    Long creatorId;
    String creator;
    String createTime;
}
