package io.boot.fast.dao.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 围栏使用统计
 */
@ApiModel("围栏使用统计")
@Data
public class FenceUsageStatisticsVo {
    /**
     * 围栏总数量
     */
    @ApiModelProperty("围栏总数量")
    private Integer FenceCount;
    /**
     * 围栏使用的数量
     */
    @ApiModelProperty("围栏使用的数量")
    private Integer FenceUsageCount;
    /**
     * 围栏未使用的数量
     */
    @ApiModelProperty("围栏未使用的数量")
    private Integer FenceNotUsageCount;
    /**
     * 围栏使用的占比
     */
    @ApiModelProperty("围栏使用的占比")
    private BigDecimal FenceUsageRatio;
}
