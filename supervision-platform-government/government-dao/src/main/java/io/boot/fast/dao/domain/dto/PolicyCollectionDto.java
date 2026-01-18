package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
public class PolicyCollectionDto {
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

    /**
     * 企业类型 字典 {@link io.boot.fast.common.constant.DictTypeConstants#COMPANY_TYPE}
     */
    @ApiModelProperty("企业类型 字典")
    private String companyType;

    /**
     * 合作企业Id
     */
    @ApiModelProperty("合作企业Id")
    private Long companyId;

    /**
     * 合作企业名称
     */
    @ApiModelProperty(value = "合作企业名称")
    private String companyName;

    /**
     * 合作企业编码
     */
    @ApiModelProperty("合作企业编码")
    private String companyCode;

    @ApiModelProperty(value = "服务商ID")
    private Long serviceCompanyId;

    /**
     * 服务商名称
     */
    @ApiModelProperty(value = "服务商名称")
    private String serviceCompanyName;
}
