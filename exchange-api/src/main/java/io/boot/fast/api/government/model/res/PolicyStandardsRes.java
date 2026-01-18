package io.boot.fast.api.government.model.res;

import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

@ApiModel(description = "政策标准表")
@Data
public class PolicyStandardsRes  implements Serializable {
    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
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

    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty(value = "修改时间")
    private LocalDateTime updateTime;

}
