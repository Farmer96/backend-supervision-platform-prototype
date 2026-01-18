package io.boot.fast.dao.domain.entity;

import io.boot.fast.common.annotation.Excel;
import io.boot.fast.common.annotation.Excel.ColumnType;
import io.boot.fast.common.domain.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Index;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 字典数据表 sys_dict_data
 *
 * @author admin
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_dict_data", indexes = {
        @Index(name = "idx_sys_dict_data_dict_type", columnList = "dictType")
})
//@org.hibernate.annotations.Table(appliesTo = "sys_dict_data", comment = "字典数据表")
public class SysDictData extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 字典排序
     */
    @Excel(name = "字典排序", cellType = ColumnType.NUMERIC)
    //@Column(columnDefinition = "int(9) COMMENT '字典排序'")
    private Long dictSort;

    /**
     * 字典标签
     */
    @Excel(name = "字典标签")
    @NotBlank(message = "字典标签不能为空")
    @Size(min = 0, max = 100, message = "字典标签长度不能超过100个字符")
    //@Column(columnDefinition = "varchar(100) COMMENT '字典标签'")
    private String dictLabel;

    /**
     * 字典键值
     */
    @Excel(name = "字典键值")
    @NotBlank(message = "字典键值不能为空")
    @Size(min = 0, max = 100, message = "字典键值长度不能超过100个字符")
    //@Column(columnDefinition = "varchar(100) COMMENT '字典键值'")
    private String dictValue;

    /**
     * 字典类型
     */
    @Excel(name = "字典类型")
    @NotBlank(message = "字典类型不能为空")
    @Size(min = 0, max = 100, message = "字典类型长度不能超过100个字符")
    //@Column(columnDefinition = "varchar(100) COMMENT '字典类型'")
    private String dictType;

    /**
     * 样式属性（其他样式扩展）
     */
    @Size(min = 0, max = 100, message = "样式属性长度不能超过100个字符")
    //@Column(columnDefinition = "varchar(100) COMMENT '样式属性（其他样式扩展）'")
    private String cssClass;

    /**
     * 表格字典样式
     */
    //@Column(columnDefinition = "varchar(100) COMMENT '表格字典样式'")
    private String listClass;

    /**
     * 是否默认（Y是 N否）
     */
    @Excel(name = "是否默认", readConverterExp = "Y=是,N=否")
    //@Column(name = "is_default", columnDefinition = "varchar(10) COMMENT '是否默认（Y是 N否）'")
    private String isDefault;

    /**
     * 状态（0正常 1停用）
     */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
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
