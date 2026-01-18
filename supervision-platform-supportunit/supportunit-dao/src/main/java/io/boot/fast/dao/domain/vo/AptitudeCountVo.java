package io.boot.fast.dao.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author qq
 */
@Data
public class AptitudeCountVo {

    /**
     * 合规数量
     */
    @ApiModelProperty("合规数量")
    private Integer complianceCount;

    /**
     * 总数量
     */
    @ApiModelProperty("总数量")
    private Integer countTotal;

    /**
     * 待上报数量
     */
    @ApiModelProperty("待上报数量")
    private Integer applyCount;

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
