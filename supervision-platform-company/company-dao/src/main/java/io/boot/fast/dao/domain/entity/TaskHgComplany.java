package io.boot.fast.dao.domain.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 任务合规支持单位表
 *
 * @TableName task_hg_complany
 */

@ApiModel(description = "任务合规支持单位表")
@Table(name="task_hg_complany")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class TaskHgComplany extends BaseEntity implements Serializable {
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
    private Long taskId;

    /**
     * 任务编码
     */
    @ApiModelProperty(value = "任务编码")
    private String taskCode;

    /**
     * 任务子环节编码
     */
    @ApiModelProperty(value = "任务子环节编码")
    private String taskSonCode;

    /**
     * 开始时间
     */
    @ApiModelProperty(value = "合作开始时间")
    private LocalDateTime starttime;

    /**
     * 终止时间
     */
    @ApiModelProperty(value = "合作终止时间")
    private LocalDateTime endtime;

    /**
     * 合作状态
     */
    @ApiModelProperty("合作状态 0 未合作 1合作中 2已解约 5已过期")
    private Integer cooperativeStatus;

    /*
     * 输入方式
     */
    @ApiModelProperty(value = "输入方式:1手动，2接口")
    private Integer modtype;

    /**
     * 合规支持单位编码
     */
    @ApiModelProperty(value = "合规支持单位编码")
    private String company;

    /**
     * 合规支持单位名称
     */
    @ApiModelProperty(value = "合规支持单位名称")
    private String companyName;

    /**
     * 合规支持单位名称
     */
    @ApiModelProperty(value = "合规支持单位Code")
    private String companyCode;

    /**
     * 合规支持单位功能编码
     */
    @ApiModelProperty(value = "业务编码")
    private String complanyBusineCode;

    /**
     * 合规支持单位功能名称
     */
    @ApiModelProperty(value = "业务名称")
    private String complanyBusineName;

    /**
     * 技术编码
     */
    @ApiModelProperty(value = "技术编码")
    private String complanyTechCode;

    /**
     * 技术名称
     */
    @ApiModelProperty(value = "技术名称")
    private String complanyTechName;

    /**
     * 技术版本
     */
    @ApiModelProperty(value = "技术版本")
    private String complanyTechVersion;

    /**
     * 合规支持单位功能有效期
     */
    @ApiModelProperty(value = "合规支持单位功能有效期")
    private LocalDateTime complanyModuleLifespan;

    /**
     * 合规支持单位功能状态
     */
    @ApiModelProperty(value = "合规支持单位功能状态")
    private String complanyModuleStatus;

    /**
     * 合规支持单位功能附件
     */
    @ApiModelProperty(value = "合规支持单位功能附件")
    private String attach;

    @Override
    public String cacheFormat() {
        return null;
    }
}

