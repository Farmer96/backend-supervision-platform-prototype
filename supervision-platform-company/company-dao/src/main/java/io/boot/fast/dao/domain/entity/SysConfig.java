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
 * 参数配置表 sys_config
 *
 * @author admin
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_config")
//@org.hibernate.annotations.Table(appliesTo = "sys_config", comment = "参数配置表")
public class SysConfig extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 参数名称
     */
    @Excel(name = "参数名称")
    @NotBlank(message = "参数名称不能为空")
    @Size(min = 0, max = 100, message = "参数名称不能超过100个字符")
    //@Column(name = "config_name", columnDefinition = "varchar(100) NULL COMMENT '参数名称'")
    private String configName;

    /**
     * 参数键名
     */
    @Excel(name = "参数键名")
    @NotBlank(message = "参数键名长度不能为空")
    @Size(min = 0, max = 100, message = "参数键名长度不能超过100个字符")
    //@Column(name = "config_key", columnDefinition = "varchar(100) NULL COMMENT '参数键名'")
    private String configKey;

    /**
     * 参数键值
     */
    @Excel(name = "参数键值")
    @NotBlank(message = "参数键值不能为空")
    @Size(min = 0, max = 500, message = "参数键值长度不能超过500个字符")
    //@Column(name = "config_value", columnDefinition = "varchar(500) NULL COMMENT '参数键值'")
    private String configValue;

    /**
     * 系统内置（Y是 N否）
     */
    @Excel(name = "系统内置", readConverterExp = "Y=是,N=否")
    //@Column(name = "config_type", columnDefinition = "varchar(10) NULL COMMENT '系统内置（Y是 N否）'")
    private String configType;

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
