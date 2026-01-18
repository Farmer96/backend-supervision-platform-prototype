package io.boot.fast.api.government.model.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author qq
 */
@Data
public class AptitudeCountRes {

    /**
     * 总数量
     */
    @ApiModelProperty("总数量")
    private Integer countTotal;

    /**
     * 合规数量
     */
    @ApiModelProperty("合规数量")
    private Integer complianceCount;

    /**
     * 待上报数量
     */
    @ApiModelProperty("待上报数量")
    private Integer applyCount = 0;

    /**
     * 待审批数量
     */
    @ApiModelProperty("待审批数量")
    private Integer approvalCount;

    /**
     * 资质文件地址
     */
    @ApiModelProperty("已退回数量")
    private Integer returnCount;

}
