package io.boot.fast.dao.domain.entity;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import javax.validation.constraints.NotBlank;

import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.EqualsAndHashCode;


@ApiModel(description = "反馈信息表")
@Table(name = "feedbackInfo")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class FeedbackInfo extends BaseEntity implements Serializable{

    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 问题编号
     */
    @ApiModelProperty(value = "问题编号")
    private String problemCode;

    /**
     * 服务企业
     */
    @ApiModelProperty(value = "服务企业")
    private String serviceComplay;

    /**
     * 服务企业名称
     */
    @ApiModelProperty(value = "服务企业名称")
    private String serviceComplayName;

    /**
     * 合规业务编号
     */
    @ApiModelProperty(value = "合规业务编号")
    private String businessCode;

    /**
     * 合规业务名称
     */
    @ApiModelProperty(value = "合规业务名称")
    private String businessName;

    /**
     * 合规技术编号
     */
    @ApiModelProperty(value = "合规技术编号")
    private String techCode;

    /**
     * 合规技术名称
     */
    @ApiModelProperty(value = "合规技术名称")
    private String techName;

    /**
     * 问题描述
     */
    @ApiModelProperty(value = "问题描述")
    private String describe;

    /**
     * 反馈时间
     */
    @ApiModelProperty(value = "反馈时间")
    private LocalDateTime feedbacktime;

    /**
     * 优先级
     */
    @ApiModelProperty(value = "优先级")
    private String priority;

    /**
     * 状态
     */
    @ApiModelProperty(value = "状态")
    private String status;

    @Override
    public String cacheFormat() {
        return null;
    }
}
