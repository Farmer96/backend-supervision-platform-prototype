package io.boot.fast.api.government.model.res;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author qq
 */
@Data
public class CompanyListRes {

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
     * 合作企业Code
     */
    @ApiModelProperty("合作企业Code")
    private String cooperativeCompanyCode;

    /**
     * 合作状态
     */
    @ApiModelProperty("合作状态 0 未合作 1合作中 2已解约 5已过期")
    private Integer cooperativeStatus;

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
     * 围栏数
     */
    @ApiModelProperty("围栏数")
    private Integer fenceNumber;

    @JsonIgnore
    private List<String> aptitudeApprovalStatusList;

    @ApiModelProperty("企业资质统计")
    private AptitudeCountRes aptitudeCountRes;
}
