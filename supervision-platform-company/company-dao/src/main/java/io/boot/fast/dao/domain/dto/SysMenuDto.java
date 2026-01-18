package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("菜单日志提交参数")
public class SysMenuDto {

    @ApiModelProperty("菜单Id")
    private Long menuId;
    @ApiModelProperty("菜单名称，支持模糊查询")
    private String menuName;
    @ApiModelProperty("显示状态（0显示 1隐藏）")
    private Integer visible;

    @ApiModelProperty("菜单状态（0正常 1停用）")
    private Integer status;


    @ApiModelProperty(value = "用户Id",required = false)
    private Long userId;

}
