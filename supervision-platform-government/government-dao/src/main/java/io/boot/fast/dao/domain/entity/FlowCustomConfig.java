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
 * 流程自定义配置表
 */
@ApiModel(description = "流程自定义配置表")
@TableName(value = "flow_custom_config")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class FlowCustomConfig extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 流程配置名称
     */
    @ApiModelProperty(value = "流程配置名称")
    private String flowCustomConfigName;

    /**
     * 流程类型ID
     */
    @ApiModelProperty(value = "流程类型ID")
    private Long flowTypeId;

    /**
     * 流程类型名称
     */
    @ApiModelProperty(value = "流程类型名称")
    private String flowTypeName;

    /**
     * 流程类型Code
     */
    @ApiModelProperty(value = "流程类型Code")
    private String flowTypeCode;

    /**
     * 状态
     */
    @ApiModelProperty(value = "状态 0 未发布 1 已发布 2已启用  3 停用")
    private Integer status;
    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remarks;

    @Override
    public String cacheFormat() {
        return null;
    }
}