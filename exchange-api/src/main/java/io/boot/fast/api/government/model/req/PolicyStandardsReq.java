package io.boot.fast.api.government.model.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
public class PolicyStandardsReq {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 标题
     */
    @ApiModelProperty(value = "标题")
    private String title;


    /**
     * 简介
     */
    @ApiModelProperty(value = "简介")
    private String Introduction;

    /**
     * 技术名称
     */
    @ApiModelProperty(value = "状态 0新增 1 已发布")
    private Integer status;

    /**
     * 发布时间
     */
    @ApiModelProperty(value = "发布开始时间")
    private Date publishStartTime;

    /**
     * 发布时间
     */
    @ApiModelProperty(value = "发布结束时间")
    private Date publishEndTime;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建开始时间")
    private LocalDateTime createStartTime;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建结束时间")
    private LocalDateTime createEndTime;

    @ApiModelProperty(value = "分页页码")
    private Integer  pageNum;

    @ApiModelProperty(value = "分页数量")
    private Integer  pageSize;
}
