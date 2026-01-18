package io.boot.fast.dao.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 围栏统计
 */
@Data
public class ElectronicFenceStatisticsVo {
    /**
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    private Long companyId;
    /**
     * 企业名称
     */
    @ApiModelProperty("企业名称")
    private String companyName;
    /**
     * 企业类型
     */
    @ApiModelProperty("企业类型")
    private String companyType;
    /**
     * 围栏数量
     */
    @ApiModelProperty("围栏数量")
    private Integer fenceCount;
    /**
     * 围栏总里程
     */
    @ApiModelProperty("围栏总里程")
    private BigDecimal fenceSumMileage;
    /**
     * 围栏使用的数量
     */
    @ApiModelProperty("围栏使用的数量")
    private Integer fenceUsageCount;
    /**
     * 围栏未使用的数量
     */
    @ApiModelProperty("围栏未使用的数量")
    private Integer fenceNotUsageCount;
    /**
     * 围栏使用的占比
     */
    @ApiModelProperty("围栏使用的占比")
    private BigDecimal fenceUsageRatio;
}
