package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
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
import java.util.Date;

@ApiModel(description = "政策标准表")
@Table(name = "policy_standards")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class PolicyStandards extends BaseEntity implements Serializable {
    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 标题
     */
    @NotBlank(message = "标题不能为空")
    @ApiModelProperty(value = "标题")
    private String title;


    /**
     * 简介
     */
    @ApiModelProperty(value = "简介")
    private String Introduction;

    /**
     * 详情
     */
    @NotBlank(message = "详情不能为空")
    @ApiModelProperty(value = "详情")
    private String content;

    /**
     * 技术名称
     */
    @ApiModelProperty(value = "状态 0新增 1 已发布")
    private Integer status;

    /**
     * 发布时间
     */
    @ApiModelProperty(value = "发布时间")
    private Date publishTime;

    @Override
    public String cacheFormat() {
        return null;
    }
}
