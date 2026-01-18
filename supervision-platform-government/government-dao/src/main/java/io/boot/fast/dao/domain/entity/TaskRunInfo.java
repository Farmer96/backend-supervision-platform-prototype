package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Entity;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 采集任务日志信息表
 */
@Data
@ApiModel(description = "采集任务日志信息表")
@TableName(value = "task_run_info")
@Entity
public class TaskRunInfo extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID")
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    private Long id;

    /**
     * 任务ID
     */
    @ApiModelProperty(value = "任务ID")
    @NotNull(message = "任务ID不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    private Long taskId;

    /**
     * 任务时间
     */
    @ApiModelProperty(value = "任务时间")
    private LocalDateTime taskStartTime;

    /**
     * 流程ID
     */
    @ApiModelProperty(value = "流程ID")
    private Long taskProcessId;

    /**
     * 区域
     */
    @ApiModelProperty(value = "区域")
    private String taskCity;

    /**
     * 围栏ID
     */
    @ApiModelProperty(value = "围栏ID")
    private Long taskWlId;

    /**
     * 日志状态
     */
    @ApiModelProperty(value = "日志状态")
    private Integer taskStatus;
    /**
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    @NotNull(message = "企业ID不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    private Long companyId;


    @Override
    public String cacheFormat() {
        return null;
    }
}