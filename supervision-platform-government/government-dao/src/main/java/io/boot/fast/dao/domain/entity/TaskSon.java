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
import javax.validation.constraints.NotNull;
import java.io.Serializable;


/**
 * 任务子表
 *
 * @TableName task_son
 */
@ApiModel(description = "任务子表")
@Table(name = "task_son")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class TaskSon extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    private Long id;

    /**
     * 任务名称
     */
    @ApiModelProperty(value = "子任务名称")
    private String taskSonName;

    /**
     * 任务编码
     */
    @ApiModelProperty(value = "子任务编码")
    private String taskSonCode;

    /**
     *
     */
    @ApiModelProperty(value = "")
    private String taskNone;

    /**
     * 关联任务id
     */
    @ApiModelProperty(value = "关联任务id")
    @NotNull(message = "任务id不能为空", groups = {UpdateGroup.class, InsertGroup.class})
    private Long taskId;

    @ApiModelProperty(value = "关联任务Code")
    @NotNull(message = "任务Code不能为空", groups = {UpdateGroup.class, InsertGroup.class})
    private String taskCode;

    /**
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    @NotNull(message = "企业ID不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    private Long companyId;
    /**
     * 任务状态,0:异常,1:正常
     */
    @ApiModelProperty(value = "任务状态,0:异常,1:正常")
    private Integer taskStatus;

    @Override
    public String cacheFormat() {
        return null;
    }
}