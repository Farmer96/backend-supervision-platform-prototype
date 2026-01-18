package io.boot.fast.dao.domain.entity;

import io.boot.fast.common.domain.tree.TreeSelect;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 部门表 sys_dept
 *
 * @author admin
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_dept")
//@org.hibernate.annotations.Table(appliesTo = "sys_dept", comment = "部门表")
public class SysDept extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 父部门ID
     */
    @ApiModelProperty("父部门ID")
    //@Column(columnDefinition = "bigint(20) COMMENT '父部门ID'")
    private Long parentId;

    /**
     * 祖级列表
     */
    @ApiModelProperty("祖级列表")
    //@Column(columnDefinition = "varchar(100) COMMENT '祖级列表'")
    private String ancestors;

    /**
     * 部门名称
     */
    @ApiModelProperty("部门名称")
    @NotBlank(message = "部门名称不能为空")
    @Size(min = 0, max = 30, message = "部门名称长度不能超过30个字符")
    //@Column(columnDefinition = "varchar(30) COMMENT '部门名称'")
    private String deptName;

    /**
     * 显示顺序
     */
    @ApiModelProperty("显示顺序")
    @NotBlank(message = "显示顺序不能为空")
    //@Column(columnDefinition = "varchar(10) COMMENT '显示顺序'")
    private String orderNum;

    /**
     * 负责人
     */
    @ApiModelProperty("负责人")
    //@Column(columnDefinition = "varchar(30) COMMENT '负责人'")
    private String leader;

    /**
     * 联系电话
     */
    @ApiModelProperty("联系电话")
    @Size(min = 0, max = 11, message = "联系电话长度不能超过11个字符")
    //@Column(columnDefinition = "varchar(30) COMMENT '联系电话'")
    private String phone;

    /**
     * 邮箱
     */
    @ApiModelProperty("邮箱")
    @Email(message = "邮箱格式不正确")
    @Size(min = 0, max = 50, message = "邮箱长度不能超过50个字符")
    //@Column(columnDefinition = "varchar(50) COMMENT '邮箱'")
    private String email;

    /**
     * 部门状态:0正常,1停用
     */
    @ApiModelProperty("部门状态:0正常,1停用")
    //@Column(columnDefinition = "varchar(10) COMMENT '部门状态:0正常,1停用'")
    private String status;

    /**
     * 删除标志（0代表存在 2代表删除）
     */
    @ApiModelProperty("删除标志（0代表存在 2代表删除）")
    //@Column(columnDefinition = "varchar(10) COMMENT '删除标志（0代表存在 2代表删除）'")
    private String delFlag;

    /**
     * 子部门
     */
    @ApiModelProperty("子部门")
    @Transient
    private List<SysDept> children = new ArrayList<SysDept>();

    public TreeSelect toTreeSelect() {
        TreeSelect treeSelect = new TreeSelect();
        treeSelect.setId(getId());
        treeSelect.setLabel(getDeptName());
        treeSelect.setChildren(getChildren().stream().map(SysDept::toTreeSelect).collect(Collectors.toList()));
        return treeSelect;
    }

    @Override
    public String cacheFormat() {
        return null;
    }
}
