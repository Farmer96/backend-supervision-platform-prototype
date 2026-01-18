package io.boot.fast.dao.domain.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author qq
 */
@Data
public class CompanyListVo {

    @ApiModelProperty("企业id")
    private Long id;
    /**
     * 企业名称
     */
    @ApiModelProperty("企业名称")
    private String companyName;

    /**
     * 企业Code
     */
    @ApiModelProperty("企业Code")
    private String companyCode;

    /**
     * 省份code
     */
    @ApiModelProperty("省份code")
    private String provinceCode;

    /**
     * 省份
     */
    @ApiModelProperty("省份名称")
    private String provinceName;

    /**
     * 城市code
     */
    @ApiModelProperty("城市code")
    private String cityCode;

    /**
     * 城市名称
     */
    @ApiModelProperty("城市名称")
    private String cityName;

    /**
     * 区县Code
     */
    @ApiModelProperty("区县ID")
    private String areaCode;

    /**
     * 区县名称
     */
    @ApiModelProperty("区县名称")
    private String areaName;

    /**
     * 企业logo
     */
    @ApiModelProperty("企业logo")
    private String companyLogo;

    /**
     * 企业介绍
     */
    @ApiModelProperty("企业介绍")
    private String companyIntroduction;

    /**
     * 企业法人
     */
    @ApiModelProperty("企业法人")
    private String companyLegalPerson;

    /**
     * 企业网址
     */
    @ApiModelProperty("企业网址")
    private String companyWebsite;

    /**
     * 企业状态
     */
    @ApiModelProperty("企业状态 0正常 1异常 2暂停")
    private Integer status;

    /**
     * 企业注册时间
     */
    @ApiModelProperty("企业注册时间")
    private String registerTime;

    /**
     * 企业注册资本
     */
    @ApiModelProperty("企业注册资本")
    private String registerCapital;

    /**
     * 企业类型 字典 {@link io.boot.fast.common.constant.DictTypeConstants#COMPANY_TYPE}
     */
    @ApiModelProperty("企业类型,字典company_type")
    private String companyType;

    @ApiModelProperty("企业类型文本")
    private String companyTypeText;


    /**
     * 企业服务url地址
     */
    @ApiModelProperty("企业服务url地址")
    private String companyUrl;

    /**
     * 企业地址
     */
    private String companyAddr;

    /**
     * 企业资质情况
     */
    @ApiModelProperty("企业资质情况,字典company_aptitude_status")
    private String companyAptitudeStats;

    @ApiModelProperty("企业资质情况文本")
    private String companyAptitudeStatsText;

    /**
     * 企业信誉评分（0-100）
     */
    @ApiModelProperty("企业信誉评分")
    private double companyScore;
    /**
     * 车辆数
     */
    @ApiModelProperty("车辆数")
    private Integer carNumber;

    /**
     * 异常数量
     */
    @ApiModelProperty("异常数量")
    private Integer errorNumber;
    /**
     * 围栏数
     */
    @ApiModelProperty("围栏数")
    private Integer fenceNumber;

    @ApiModelProperty("企业资质统计")
    private AptitudeCountVo aptitudeCountVo;

    @JsonIgnore
    private List<String> aptitudeApprovalStatusList;

}
