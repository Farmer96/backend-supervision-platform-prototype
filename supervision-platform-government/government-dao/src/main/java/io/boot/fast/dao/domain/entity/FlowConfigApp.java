package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import java.io.Serializable;

/**
 * 流程配置表
 */
@ApiModel(description = "流程配置应用关联表")
@TableName(value = "flow_config_app")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class FlowConfigApp extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 流程配置ID
     */
    @ApiModelProperty(value = "流程配置ID")
    private Long flowConfigId;

    /**
     * 应用类型名称 {@link io.boot.fast.common.enums.AppTypeEnum}
     */
    @ApiModelProperty(value = "应用类型名称")
    private String typeName;

    /**
     * 应用类型code {@link io.boot.fast.common.enums.AppTypeEnum}
     */
    @ApiModelProperty(value = "应用类型code")
    private String typeCode;

    /**
     * 排序
     */
    @ApiModelProperty(value = "排序")
    private Integer sort;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remarks;

    /**
     * 是否已配置 0:未配置 1：已配置
     */
    private Integer configured;

    @Override
    public String cacheFormat() {
        return null;
    }
}