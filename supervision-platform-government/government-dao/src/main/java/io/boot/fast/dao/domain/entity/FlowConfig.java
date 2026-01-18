package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import javax.persistence.Entity;

/**
 * 流程配置表
 */
@ApiModel(description = "流程配置表")
@TableName(value = "flow_config")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class FlowConfig extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 工作流的编码
     */
    @ApiModelProperty(value = "工作流的编码")
    private String workflowCode;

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
     * 审批人ID,-1代表当前用户
     */
    @ApiModelProperty(value = "审批人ID,-1代表当前用户")
    private Long approveUserId;

    /**
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private Long companyId;

    /**
     * 审批角色
     */
    @ApiModelProperty(value = "审批角色")
    private String approveRole;


    @Override
    public String cacheFormat() {
        return null;
    }
}