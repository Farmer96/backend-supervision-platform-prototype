package io.boot.fast.dao.domain.entity;

import io.boot.fast.common.domain.entity.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;

/**
 * @author qq
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "company_info")
public class CompanyInfo extends BaseEntity {

    /**
     * 企业名称
     */
    private Long id;

    /**
     * 企业名称
     */
    private String companyName;

    /**
     * 企业编码
     */
    private String companyCode;

    /**
     * 企业类型 字典 {@link io.boot.fast.common.constant.DictTypeConstants#COMPANY_TYPE}
     */
    private String companyType;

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
     * 企业备注
     */
    @ApiModelProperty("企业备注")
    private String remarks;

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
     * 企业地址
     */
    private String companyAddr;

    private String companyNode;

    /**
     * 企业服务url地址
     */
    private String companyUrl;

    /**
     * 企业合规状态 字典 {@link io.boot.fast.common.constant.DictTypeConstants#COMPANY_STATUS}
     */
    private String companyStats;

    /**
     * 企业采集开关 0 关闭 1 开启
     */
    private Integer companySwitch;

    /**
     * 企业信誉评分（0-100）
     */
    private Double companyScore;

    /**
     * 接口授权key
     */
    private String accessKey;
    /**
     * 接口授权secret
     */
    private String accessSecret;

    /**
     * 合作企业Code
     */
    @ApiModelProperty("合作企业Code")
    private String cooperativeCompanyCode;

    @Override
    public String cacheFormat() {
        return null;
    }
}
