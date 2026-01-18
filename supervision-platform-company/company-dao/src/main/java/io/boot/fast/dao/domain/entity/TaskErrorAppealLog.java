package io.boot.fast.dao.domain.entity;

import io.boot.fast.common.domain.entity.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.io.Serializable;

/**
 * 异常数据申诉日志表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Table(name = "task_error_appeal_log")
@Entity
public class TaskErrorAppealLog extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "异常日志id")
    private Long taskErrorBaseId;
    /**
     * {@link io.boot.fast.common.constant.DictTypeConstants#EVENT_APPEAL_STATUS}
     */
    @ApiModelProperty(value = "申诉状态 字典event_appeal_status")
    private String appealStatus;

    @ApiModelProperty(value = "申诉类型 1 企业申诉  2合规申诉")
    private Integer appealType;

    @ApiModelProperty(value = "申诉描述")
    private String appealDesc;

    @ApiModelProperty(value = "申诉附件")
    private String appealAttach;

    @ApiModelProperty(value = "申诉回执")
    private String appealRemark;


    @Override
    public String cacheFormat() {
        return null;
    }
}