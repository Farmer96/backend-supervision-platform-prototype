package io.boot.fast.dao.domain.entity;

import io.boot.fast.common.annotation.Excel;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 字典类型表 sys_dict_type
 *
 * @author admin
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_dict_type")
//@org.hibernate.annotations.Table(appliesTo = "sys_dict_type", comment = "字典类型表")
public class SysDictType extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 字典名称
     */
    @Excel(name = "字典名称")
    @ApiModelProperty("字典名称")
    @NotBlank(message = "字典名称不能为空")
    @Size(min = 0, max = 100, message = "字典类型名称长度不能超过100个字符")
    //@Column(columnDefinition = "varchar(100) COMMENT '字典名称'")
    private String dictName;

    /**
     * 字典类型
     */
    @Excel(name = "字典类型")
    @ApiModelProperty("字典类型")
    @NotBlank(message = "字典类型不能为空")
    @Size(min = 0, max = 100, message = "字典类型类型长度不能超过100个字符")
    //@Column(columnDefinition = "varchar(100) COMMENT '字典类型'")
    private String dictType;

    /**
     * 状态（0正常 1停用）
     */
    @Excel(name = "状态", readConverterExp = "1=正常,0=停用")
    @ApiModelProperty("状态（1正常 0停用）")
    //@Column(columnDefinition = "varchar(10) COMMENT '状态（0正常 1停用）'")
    private String status;

    /**
     * 备注
     */
    @Size(min = 0, max = 500, message = "备注不能超过500个字符")
    //@Column(columnDefinition = "varchar(500) NULL COMMENT '备注'")
    private String remark;

    @Override
    public String cacheFormat() {
        return null;
    }
}
