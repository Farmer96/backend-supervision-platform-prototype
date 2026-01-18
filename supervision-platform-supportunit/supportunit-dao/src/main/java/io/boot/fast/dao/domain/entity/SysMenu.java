package io.boot.fast.dao.domain.entity;

import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.domain.tree.TreeSelect;
import io.boot.fast.dao.domain.dto.SysRoleDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单权限表 sys_menu
 *
 * @author admin
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_menu")
//@org.hibernate.annotations.Table(appliesTo = "sys_menu", comment = "菜单权限表")
public class SysMenu extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 菜单名称
     */
    @ApiModelProperty("菜单名称")
    @NotBlank(message = "菜单名称不能为空")
    @Size(min = 0, max = 50, message = "菜单名称长度不能超过50个字符")
    //@Column(columnDefinition = "varchar(50) COMMENT '菜单名称'")
    private String menuName;

    /**
     * 父菜单名称
     */
    @ApiModelProperty("父菜单名称")
    //@Column(columnDefinition = "varchar(50) COMMENT '父菜单名称'")
    private String parentName;

    /**
     * 父菜单ID
     */
    @ApiModelProperty("父菜单ID")
    //@Column(columnDefinition = "bigint(20) COMMENT '父菜单ID'")
    private Long parentId;

    /**
     * 显示顺序
     */
    @ApiModelProperty("显示顺序")
//    @NotBlank(message = "显示顺序不能为空")
    //@Column(columnDefinition = "varchar(10) COMMENT '显示顺序'")
    @Deprecated
    private String orderNum;

    /**
     * 路由地址
     */
    @ApiModelProperty("路由地址")
    @Size(min = 0, max = 200, message = "路由地址不能超过200个字符")
    //@Column(columnDefinition = "varchar(200) COMMENT '路由地址'")
    private String path;

    /**
     * 组件路径
     */
    @ApiModelProperty("组件路径")
    @Size(min = 0, max = 255, message = "组件路径不能超过255个字符")
    //@Column(columnDefinition = "varchar(255) COMMENT '组件路径'")
    @Deprecated
    private String component;

    /**
     * 路由参数
     */
    @ApiModelProperty("路由参数")
    //@Column(columnDefinition = "varchar(255) COMMENT '路由参数'")
    @Deprecated
    private String query;

    /**
     * 是否为外链（0是 1否）
     */
    @ApiModelProperty("是否为外链（0是 1否）")
    //@Column(columnDefinition = "char(1) COMMENT '是否为外链（0是 1否）'")
    @Deprecated
    private String isFrame;

    /**
     * 是否缓存（0缓存 1不缓存）
     */
    @ApiModelProperty("是否缓存（0缓存 1不缓存）")
    //@Column(columnDefinition = "char(1) COMMENT '是否缓存（0缓存 1不缓存）'")
    @Deprecated
    private String isCache;

    /**
     * 类型（M目录 C菜单 F按钮）
     */
    @ApiModelProperty("类型（M目录 C菜单 F按钮）")
//    @NotBlank(message = "菜单类型不能为空")
    //@Column(columnDefinition = "char(1) COMMENT '类型（M目录 C菜单 F按钮）'")
    @Deprecated
    private String menuType;

    /**
     * 显示状态（0显示 1隐藏）
     */
    @ApiModelProperty("显示状态（0显示 1隐藏）")
    //@Column(columnDefinition = "char(1) COMMENT '显示状态（0显示 1隐藏）'")
    @Deprecated
    private String visible;

    /**
     * 菜单状态（0正常 1停用）
     */
    @ApiModelProperty("菜单状态（0正常 1停用）")
    //@Column(columnDefinition = "char(1) COMMENT '菜单状态（0正常 1停用）'")
    private String status;

    /**
     * 权限字符串
     */
    @ApiModelProperty("权限字符串")
    @Size(min = 0, max = 100, message = "权限标识长度不能超过100个字符")
    //@Column(columnDefinition = "varchar(100) COMMENT '权限字符串'")
    @Deprecated
    private String perms;

    /**
     * 菜单图标
     */
    @ApiModelProperty("菜单图标")
    //@Column(columnDefinition = "varchar(100) COMMENT '菜单图标'")
    @Deprecated
    private String icon;

    /**
     * 备注
     */
    @Size(min = 0, max = 500, message = "备注不能超过500个字符")
    //@Column(columnDefinition = "varchar(500) NULL COMMENT '备注'")
    private String remark;

    /**
     * 菜单角色
     */
    @Transient
    private List<SysRoleDto> roles;

    /**
     * 子菜单
     */
    @ApiModelProperty("子菜单")
    @Transient
    private List<SysMenu> children = new ArrayList<SysMenu>();

    public TreeSelect toTreeSelect() {
        TreeSelect treeSelect = new TreeSelect();
        treeSelect.setId(getId());
        treeSelect.setLabel(getMenuName());
        treeSelect.setChildren(getChildren().stream().map(SysMenu::toTreeSelect).collect(Collectors.toList()));
        return treeSelect;
    }

    @Override
    public String cacheFormat() {
        return null;
    }
}
