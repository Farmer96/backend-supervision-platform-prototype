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
@ApiModel(description = "流程配置节点表")
@TableName(value = "flow_config_node")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class FlowConfigNode extends BaseEntity implements Serializable {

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
     * 流程配置应用ID
     */
    @ApiModelProperty(value = "流程配置应用ID")
    private Long flowConfigAppId;

    /**
     * 应用类型名称 {@link io.boot.fast.common.enums.AppTypeEnum}
     */
    @ApiModelProperty(value = "应用类型名称")
    private String appTypeName;

    /**
     * 应用类型Code {@link io.boot.fast.common.enums.AppTypeEnum}
     */
    @ApiModelProperty(value = "应用类型Code")
    private String appTypeCode;

    /**
     * 节点编码
     */
    @ApiModelProperty(value = "节点编码")
    private String nodeCode;

    /**
     * 节点名称
     */
    @ApiModelProperty(value = "节点名称")
    private String nodeName;

    /**
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private Long companyId;

    /**
     * 企业Code
     */
    @ApiModelProperty(value = "企业Code")
    private String companyCode;

    /**
     * 企业名称
     */
    @ApiModelProperty(value = "企业名称")
    private String companyName;

    /**
     * 排序
     */
    @ApiModelProperty(value = "排序")
    private Integer sort;

    @ApiModelProperty(value = "标识退回节点")
    private Integer isReturnNode;

    @Override
    public String cacheFormat() {
        return null;
    }
}