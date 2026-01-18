package io.boot.fast.dao.domain.entity;

import io.boot.fast.common.annotation.Excel;
import io.boot.fast.common.domain.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 岗位表 sys_post
 *
 * @author admin
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_post")
//@org.hibernate.annotations.Table(appliesTo = "sys_post", comment = "岗位表")
public class SysPost extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 岗位编码
     */
    @Excel(name = "岗位编码")
    @NotBlank(message = "岗位编码不能为空")
    @Size(min = 0, max = 64, message = "岗位编码长度不能超过64个字符")
    //@Column(columnDefinition = "varchar(64) NULL COMMENT '岗位编码'")
    private String postCode;

    /**
     * 岗位名称
     */
    @Excel(name = "岗位名称")
    @NotBlank(message = "岗位名称不能为空")
    @Size(min = 0, max = 50, message = "岗位名称长度不能超过50个字符")
    //@Column(columnDefinition = "varchar(50) NULL COMMENT '岗位名称'")
    private String postName;

    /**
     * 岗位排序
     */
    @Excel(name = "岗位排序")
    @NotBlank(message = "显示顺序不能为空")
    //@Column(columnDefinition = "varchar(10) NULL COMMENT '岗位排序'")
    private String postSort;

    /**
     * 状态（0正常 1停用）
     */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    //@Column(columnDefinition = "varchar(10) NULL COMMENT '状态（0正常 1停用）'")
    private String status;

    /**
     * 备注
     */
    @Size(min = 0, max = 500, message = "备注不能超过500个字符")
    //@Column(name = "remark", columnDefinition = "varchar(500) NULL COMMENT '备注'")
    private String remark;

    @Override
    public String cacheFormat() {
        return null;
    }
}
