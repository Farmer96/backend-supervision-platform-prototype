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
 * 流程类型表
 */
@ApiModel(description = "流程类型表")
@TableName(value = "flow_type")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class FlowType extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 流程类型名称
     */
    @ApiModelProperty(value = "流程类型名称")
    private String flowTypeName;

    /**
     * 流程类型code
     */
    @ApiModelProperty(value = "流程类型code")
    private String flowTypeCode;

    /**
     * 模块名称
     */
    @ApiModelProperty(value = "模块名称")
    private String moduleName;

    /**
     * 状态
     */
    @ApiModelProperty(value = "状态 0 禁用 1 启用")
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