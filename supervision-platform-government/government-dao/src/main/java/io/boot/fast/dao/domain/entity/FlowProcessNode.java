package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.enums.FlowProcessNodeActionEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 流程节点记录表
 */
@ApiModel(description = "流程节点记录表")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@TableName(value = "flow_process_node")
public class FlowProcessNode extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID")
    private Long id;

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
     * 流程ID
     */
    @ApiModelProperty(value = "流程ID")
    private Long processId;

    /**
     * 审批开始时间
     */
    @ApiModelProperty(value = "审批开始时间")
    private LocalDateTime startTime;

    /**
     * 审批时间
     */
    @ApiModelProperty(value = "审批时间")
    private LocalDateTime approvalTime;

    /**
     * 审批人用户ID
     */
    @ApiModelProperty(value = "审批人用户ID")
    private Long approvalUserId;

    /**
     * 审批人用户ID
     */
    @ApiModelProperty(value = "审批人用户姓名")
    private String approvalUserName;

    /**
     * 审批动作,AGREE:同意,RETURN:退回{@link FlowProcessNodeActionEnum}
     */
    @ApiModelProperty(value = "审批动作,AGREE:同意,RETURN:退回")
    private String nodeAction;

    /**
     * 审批意见
     */
    @ApiModelProperty(value = "审批意见")
    private String approvalOpinion;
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

    /**
     * 审批人json数据
     */
    @ApiModelProperty(value = "审批人json数据")
    private String approveJsonData;

    @ApiModelProperty(value = "标识退回节点")
    private Integer isReturnNode;

    /**
     * 应用端
     */
    @ApiModelProperty(value = "应用端")
    private String application;

    /**
     * 任务异常退回类型
     */
    @ApiModelProperty(value = "任务异常退回类型")
    private String taskErrorReturnType;


    @Override
    public String cacheFormat() {
        return null;
    }
}