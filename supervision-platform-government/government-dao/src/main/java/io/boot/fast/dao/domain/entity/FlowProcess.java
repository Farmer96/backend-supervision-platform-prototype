package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.enums.FlowProcessStatusEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;
import javax.persistence.Entity;

/**
 * 流程信息表
 */
@ApiModel(description = "流程信息表")
@TableName(value = "flow_process")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class FlowProcess extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.INPUT)
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 工作流的编码
     */
    @ApiModelProperty(value = "工作流的编码")
    private String workflowCode;

    /**
     * 业务类型
     */
    @ApiModelProperty(value = "业务类型")
    private String businessType;

    /**
     * 业务ID
     */
    @ApiModelProperty(value = "业务ID")
    private String businessId;

    /**
     * 流程状态{@link FlowProcessStatusEnum}
     */
    @ApiModelProperty(value = "流程状态")
    private Integer workflowStatus;

    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间")
    private LocalDateTime endTime;

    /**
     * 提交人用户ID
     */
    @ApiModelProperty(value = "提交人用户ID")
    private Long submitUserId;

    /**
     * 提交人用户ID
     */
    @ApiModelProperty(value = "提交人用户名字")
    private String submitUserName;


    /**
     * 提交时间
     */
    @ApiModelProperty(value = "提交时间")
    private LocalDateTime submitTime;

    /**
     * 企业ID
     */
    @ApiModelProperty(value = "企业ID")
    private Long companyId;

    @Override
    public String cacheFormat() {
        return null;
    }
}