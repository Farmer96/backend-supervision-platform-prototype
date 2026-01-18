package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;


/**
 * 任务围栏表
 *
 * @TableName task_fence
 */
@ApiModel(description = "任务围栏表")
@Table(name = "task_fence")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class TaskFence extends BaseEntity implements Serializable {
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
     * 任务ID
     */
    @ApiModelProperty(value = "任务Code")
    @NotNull(message = "任务Code不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    private String taskCode;

    /**
     * 围栏ID
     */
    @ApiModelProperty(value = "围栏ID")
    @NotNull(message = "围栏ID不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    private Long fenceId;

    /**
     *
     */
    @ApiModelProperty(value = "")
    private Short status;

    /**
     * 围栏编码
     */
    @ApiModelProperty(value = "围栏编码")
    private String fenceCode;

    /*
     * 围栏区域名称
     */
    @ApiModelProperty(value = "围栏区域名称")
    private String eareName;

    /*
     * 围栏区域编码
     */
    @ApiModelProperty(value = "围栏区域编码")
    private String eareCode;

    /**
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    @NotNull(message = "企业ID不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    private Long companyId;

    /**
     * 围栏类型,字典:wl_type
     */
    @ApiModelProperty(value = "围栏类型,字典:wl_type")
    private Integer fenceType;

    @ApiModelProperty(value = "围栏围栏子类")
    private String fenceType1;
    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private Integer remark;
    /**
     * 校验状态,0:异常,1:正常
     */
    @ApiModelProperty(value = "校验状态,0:异常,1:正常, 2:审核退回")
    private Integer verifyStatus;

    @ApiModelProperty("使用状态")
    @TableField(exist = false)
    @Transient
    private Integer useStatus;

    @ApiModelProperty("文件类型")
    @TableField(exist = false)
    @Transient
    private String fileType;

    @ApiModelProperty(value = "围栏面积")
    private BigDecimal fenceArea;

    @ApiModelProperty(value = "围栏公里")
    private BigDecimal mileage;

    @ApiModelProperty(value = "围栏数据")
    @Column(columnDefinition = "text")
    private String fenceData;

    private static final long serialVersionUID = 1L;

    @Override
    public String cacheFormat() {
        return null;
    }
}