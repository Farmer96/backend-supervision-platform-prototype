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

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@ApiModel(description = "调度任务子表")
@Table(name = "task_scheduling_info")
public class TaskSchedulingInfo extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 任务名称
     */
    @ApiModelProperty("任务名称")
    private String taskName;

    /**
     * 调度任务Id
     */
    @ApiModelProperty("调度任务Id")
    private Long taskSchedulingId;

    /**
     * 任务类型
     */
    @ApiModelProperty("任务类型  1流程 2计算企业信誉分")
    private Integer taskType;

    /**
     * 业务ID
     */
    @ApiModelProperty("业务ID")
    private Long businessId;

    /**
     * 业务子ID
     */
    @ApiModelProperty("业务子ID")
    private Long businessSonId;

    /**
     * 任务状态
     */
    @ApiModelProperty("任务状态")
    private Integer status;

    @Override
    public String cacheFormat() {
        return null;
    }

}
