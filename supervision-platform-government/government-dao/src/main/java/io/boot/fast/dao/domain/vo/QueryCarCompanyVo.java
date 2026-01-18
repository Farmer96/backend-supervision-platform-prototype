package io.boot.fast.dao.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 所有企业的车辆信息
 */
@Data
public class QueryCarCompanyVo {
    /**
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    private Long id;
    /**
     * 企业类型 字典 {@link io.boot.fast.common.constant.DictTypeConstants#COMPANY_TYPE}
     */
    @ApiModelProperty("企业类型")
    private String companyType;
    /**
     * 企业名称
     */
    @ApiModelProperty("企业名称")
    private String companyName;
    /**
     * 车辆数量
     */
    @ApiModelProperty("车辆数量")
    private Integer carCount;

    /**
     * 活跃时间
     */
    @ApiModelProperty("活跃时间")
    private LocalDateTime createTime;

    /**
     * 运行异常车辆数量
     */
    @ApiModelProperty("运行异常车辆数量")
    private Integer errorRunCarCount;
    /**
     * 用户协议
     */
    @ApiModelProperty("用户协议")
    private String licenseStatus;
    /**
     * 企业采集开关 0 关闭 1 开启
     */
    @ApiModelProperty("企业采集开关 0 关闭 1 开启")
    private Integer companySwitch;
}
