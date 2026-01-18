package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@ApiModel(description = "调度任务表")
@Table(name = "task_scheduling")
public class TaskScheduling extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 调度任务名称
     */
    @ApiModelProperty("调度任务名称")
    private String taskSchedulingName;

    /**
     * 调度任务执行类
     */
    @ApiModelProperty("调度任务执行类")
    private String taskClass;

    /**
     * 任务类型
     */
    @ApiModelProperty("任务类型")
    private Integer taskType;

    /**
     * 任务状态
     */
    @ApiModelProperty("任务状态")
    private Integer status;


    /**
     * 任务周期
     */
    @ApiModelProperty("任务周期")
    private String TaskCycle;


    /**
     * 任务周期
     */
    @ApiModelProperty("cron表达式")
    private String cron;


    private LocalDateTime lastExecutionTime;

    private String lastExecutionStatus;

    @Override
    public String cacheFormat() {
        return null;
    }

}
