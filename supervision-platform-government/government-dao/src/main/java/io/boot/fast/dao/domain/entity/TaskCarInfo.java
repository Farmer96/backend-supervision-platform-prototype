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
 * 任务车辆表
 *
 * @TableName task_car_info
 */
@ApiModel(description = "任务车辆表")
@Table(name = "task_car_info")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class TaskCarInfo extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 任务ID
     */
    @ApiModelProperty(value = "任务ID")
    @NotNull(message = "任务ID不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    private Long taskId;

    /**
     * 车辆ID
     */
    @ApiModelProperty(value = "车辆ID")
    @NotNull(message = "车辆ID不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    private Long carId;

    /**
     * 车辆VIM
     */
    @ApiModelProperty(value = "车辆VIM")
    private String carVim;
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