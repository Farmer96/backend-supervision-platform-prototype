package io.boot.fast.dao.domain.entity;

import io.boot.fast.common.annotation.Excel;
import io.boot.fast.common.annotation.Excel.Type;
import io.boot.fast.common.annotation.Excels;
import io.boot.fast.common.annotation.SensitivePhone;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.InsertGroup;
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
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户表 sys_user
 *
 * @author admin
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_user")
//@org.hibernate.annotations.Table(appliesTo = "sys_user", comment = "用户表")
public class SysUser extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 部门ID
     */
    @Excel(name = "部门编号", type = Type.IMPORT)
    @ApiModelProperty("部门编号")
    //@Column(columnDefinition = "bigint(20) COMMENT '部门ID'")
    @Deprecated
    private Long deptId;

    /**
     * 用户账号
     */
    @Excel(name = "登录名称")
    @ApiModelProperty("登录名称")
    @NotBlank(message = "用户账号不能为空")
    @Size(min = 0, max = 30, message = "用户账号长度不能超过30个字符")
    //@Column(columnDefinition = "varchar(30) COMMENT '用户账号'")
    private String userName;

    /**
     * 用户昵称
     */
    @Excel(name = "用户名称")
    @ApiModelProperty("用户昵称")
    @NotBlank(message = "用户名称不能为空")
    @Size(min = 0, max = 30, message = "用户昵称长度不能超过30个字符")
    //@Column(columnDefinition = "varchar(30) COMMENT '用户昵称'")
    private String nickName;

    /**
     * 用户邮箱
     */
    @Excel(name = "用户邮箱")
    @ApiModelProperty("用户邮箱")
    @Email(message = "邮箱格式不正确")
    @Size(min = 0, max = 50, message = "邮箱长度不能超过50个字符")
    //@Column(columnDefinition = "varchar(50) COMMENT '用户邮箱'")
    private String email;

    /**
     * 手机号码
     */
    @Excel(name = "手机号码")
    @ApiModelProperty("手机号码")
    @Size(min = 0, max = 11, message = "手机号码长度不能超过11个字符")
    //@Column(columnDefinition = "varchar(11) COMMENT '手机号码'")
    @NotBlank(message = "手机号码不能为空")
    @SensitivePhone  //脱敏注解
    private String phonenumber;

    /**
     * 用户性别
     */
    @Excel(name = "用户性别", readConverterExp = "0=男,1=女,2=未知")
    @ApiModelProperty("用户性别{0=男,1=女,2=未知}")
    //@Column(columnDefinition = "char(1) COMMENT '用户性别'")
    private String sex;

    /**
     * 用户头像
     */
    @ApiModelProperty("用户头像")
    //@Column(columnDefinition = "varchar(255) COMMENT '用户头像'")
    private String avatar;

    /**
     * 密码
     */
    //@Column(columnDefinition = "varchar(100) COMMENT '密码'")
    @NotBlank(message = "密码不能为空", groups = {InsertGroup.class})
    private String password;

    /**
     * 帐号状态（0正常 1停用）
     */
    @Excel(name = "帐号状态", readConverterExp = "0=正常,1=停用")
    @ApiModelProperty("帐号状态{0=正常,1=停用}")
    //@Column(columnDefinition = "char(1) COMMENT '帐号状态（0正常 1停用）'")
    private String status;

    /**
     * 删除标志（0代表存在 2代表删除）
     */
    @ApiModelProperty("删除标志（0代表存在 2代表删除）")
    //@Column(columnDefinition = "char(1) COMMENT '删除标志（0代表存在 2代表删除）'")
    private String delFlag;

    /**
     * 最后登录IP
     */
    @Excel(name = "最后登录IP", type = Type.EXPORT)
    @ApiModelProperty("最后登录IP")
    //@Column(columnDefinition = "varchar(255) COMMENT '最后登录IP'")
    @Deprecated
    private String loginIp;

    /**
     * 最后登录时间
     */
    @Excel(name = "最后登录时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss", type = Type.EXPORT)
    @ApiModelProperty("最后登录时间")
    //@Column(columnDefinition = "datetime COMMENT '最后登录时间'")
    @Deprecated
    private LocalDateTime loginDate;

    /**
     * 备注
     */
    @Size(min = 0, max = 500, message = "备注不能超过500个字符")
    //@Column(columnDefinition = "varchar(500) NULL COMMENT '备注'")
    private String remark;

    /**
     * 部门对象
     */
    @Excels({@Excel(name = "部门名称", targetAttr = "deptName", type = Type.EXPORT), @Excel(name = "部门负责人", targetAttr = "leader", type = Type.EXPORT)})
    @ApiModelProperty("部门对象")
    @Transient
    private SysDept dept;

    /**
     * 角色对象
     */
    @ApiModelProperty("角色对象")
    @Transient
    private List<SysRole> roles;

    /**
     * 角色组
     */
    @ApiModelProperty("角色组")
    @Transient
    private Long[] roleIds;

    /**
     * 岗位组
     */
    @ApiModelProperty("岗位组")
    @Transient
    private Long[] postIds;

    /**
     * 角色ID
     */
    @ApiModelProperty("角色ID")
    @Transient
    private Long roleId;

    /**
     * 企业code
     */
    @ApiModelProperty("企业code")
    @Transient
    private String companyCode;

    /**
     * 企业id
     */
    @ApiModelProperty("企业id")
    @Transient
    private Long companyId;

    /**
     * 新手机号码
     */
    @ApiModelProperty("新手机号码")
    @Transient
    private String newPhonenumber;

    public SysUser() {

    }

    public SysUser(Long userId) {
        setId(userId);
    }


    public boolean isAdmin() {
        return isAdmin(getId());
    }

    public static boolean isAdmin(Long userId) {
        return userId != null && 1L == userId;
    }

    @Override
    public String cacheFormat() {
        return null;
    }
}
