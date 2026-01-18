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

}
