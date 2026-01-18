package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;


/**
 * 采集任务日志表
 *
 * @TableName task_info_log
 */
@ApiModel(description = "采集任务日志表")
@Table(name = "task_info_log")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class TaskInfoLog extends BaseEntity implements Serializable {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 任务编码
     */
    @ApiModelProperty(value = "任务编码")
    private String taskCode;

    /**
     * 中断/重启
     */
    @ApiModelProperty(value = "中断：0/重启：1")
    private Integer status;

    /**
     * 中断原因
     */
    @ApiModelProperty(value = "中断原因")
    private String interruptionReason;

    @ApiModelProperty(value = "操作端")
    private String operator;

    @Override
    public String cacheFormat() {
        return null;
    }
}