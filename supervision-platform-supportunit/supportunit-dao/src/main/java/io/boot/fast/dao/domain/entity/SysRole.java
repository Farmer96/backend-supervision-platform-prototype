package io.boot.fast.dao.domain.entity;

import io.boot.fast.common.annotation.Excel;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 角色表 sys_role
 *
 * @author admin
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_role")
//@org.hibernate.annotations.Table(appliesTo = "sys_role", comment = "角色表")
public class SysRole extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 角色名称
     */
    @Excel(name = "角色名称")
    @ApiModelProperty("角色名称")
    @NotBlank(message = "角色名称不能为空")
    @Size(min = 0, max = 30, message = "角色名称长度不能超过30个字符")
    //@Column(columnDefinition = "varchar(30) COMMENT '角色名称'")
    private String roleName;

    /**
     * 角色权限
     */
    @Excel(name = "角色权限")
    @ApiModelProperty("角色权限")
    @NotBlank(message = "权限英文字符不能为空")
    @Size(min = 0, max = 100, message = "权限字符长度不能超过100个字符")
    //@Column(columnDefinition = "varchar(100) COMMENT '角色权限'")
    @Deprecated
    private String roleKey;

    /**
     * 角色排序
     */
    @Excel(name = "角色排序")
    @ApiModelProperty("角色排序")
//    @NotBlank(message = "显示顺序不能为空")
    //@Column(columnDefinition = "varchar(10) COMMENT '角色排序'")
    @Deprecated
    private String roleSort;

    /**
     * 数据范围（1：所有数据权限；2：自定义数据权限；3：本部门数据权限；4：本部门及以下数据权限；5：仅本人数据权限）
     */
    @Excel(name = "数据范围", readConverterExp = "1=所有数据权限,2=自定义数据权限,3=本部门数据权限,4=本部门及以下数据权限,5=仅本人数据权限")
    @ApiModelProperty("数据范围（1：所有数据权限；2：自定义数据权限；3：本部门数据权限；4：本部门及以下数据权限；5：仅本人数据权限）")
    //@Column(columnDefinition = "varchar(50) COMMENT '数据范围（1：所有数据权限；2：自定义数据权限；3：本部门数据权限；4：本部门及以下数据权限；5：仅本人数据权限）'")
    @Deprecated
    private String dataScope;

    /**
     * 菜单树选择项是否关联显示（ 0：父子不互相关联显示 1：父子互相关联显示）
     */
    @ApiModelProperty("菜单树选择项是否关联显示（ 0：父子不互相关联显示 1：父子互相关联显示）")
    //@Column(columnDefinition = "tinyint(1) COMMENT '菜单树选择项是否关联显示（ 0：父子不互相关联显示 1：父子互相关联显示）'")
    @Deprecated
    private boolean menuCheckStrictly;

    /**
     * 部门树选择项是否关联显示（0：父子不互相关联显示 1：父子互相关联显示 ）
     */
    @ApiModelProperty("部门树选择项是否关联显示（0：父子不互相关联显示 1：父子互相关联显示 ）")
    //@Column(columnDefinition = "tinyint(1) COMMENT '部门树选择项是否关联显示（0：父子不互相关联显示 1：父子互相关联显示 ）'")
    @Deprecated
    private boolean deptCheckStrictly;

    /**
     * 角色状态（0正常 1停用）
     */
    @Excel(name = "角色状态", readConverterExp = "0=正常,1=停用")
    @ApiModelProperty("角色状态（0正常 1停用）")
    //@Column(columnDefinition = "char(1) COMMENT '角色状态（0正常 1停用）'")
    private String status;

    /**
     * 删除标志（0代表存在 2代表删除）
     */
    @ApiModelProperty("删除标志（0代表存在 2代表删除）")
    //@Column(columnDefinition = "char(1) COMMENT '删除标志（0代表存在 2代表删除）'")
    private String delFlag;

    /**
     * 备注
     */
    @Size(min = 0, max = 500, message = "备注不能超过500个字符")
    //@Column(columnDefinition = "varchar(500) NULL COMMENT '备注'")
    private String remark;

    /**
     * 用户是否存在此角色标识 默认不存在
     */
    @ApiModelProperty("用户是否存在此角色标识 默认不存")
    @Transient
    private boolean flag = false;

    /**
     * 菜单组
     */
    @ApiModelProperty("菜单组")
    @Transient
    private Long[] menuIds;

    /**
     * 部门组（数据权限）
     */
    @ApiModelProperty("部门组（数据权限）")
    @Transient
    private Long[] deptIds;

    public SysRole() {
    }

    public SysRole(Long roleId) {
        setId(roleId);
    }

    public boolean isAdmin() {
        return isAdmin(getId());
    }

    public static boolean isAdmin(Long roleId) {
        return roleId != null && 1L == roleId;
    }

    @Override
    public String cacheFormat() {
        return null;
    }
}
