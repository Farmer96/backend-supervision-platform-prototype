package io.boot.fast.services.domain.vo.dashboard;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author qq
 */
@Data
public class FenceVo {

    /**
     * 围栏唯一 ID
     */
    @ApiModelProperty("围栏唯一 ID")
    private Long id;
    /**
     * 围栏名称
     */
    @ApiModelProperty("围栏名称")
    private String name;

    @ApiModelProperty("围栏里程")
    private BigDecimal mileage;
    /**
     * 围栏面积（㎡）
     */
    @ApiModelProperty("围栏面积（㎡）")
    private Double area;

    @ApiModelProperty("围栏类型")
    private String fenceType;

    @ApiModelProperty("围栏是否政府审批")
    private String fenceIsComplete;

    /**
     * 启用状态
     */
    @ApiModelProperty("启用状态")
    private String status;

    /**
     * 使用状态
     */
    @ApiModelProperty("使用状态 0 未使用 1已使用 2未知")
    private Integer usageStatus;


    @ApiModelProperty("启用状态（启用/停用/审核中）")
    private String statusCode;
    /**
     * 审批时间
     */
    @ApiModelProperty("审批时间")
    private LocalDateTime approvalTime;

    /**
     * 下发时间
     */
    @ApiModelProperty("下发时间")
    private LocalDateTime createTime;

    @ApiModelProperty("企业id")
    private Long companyId;

    @ApiModelProperty("企业名称")
    private String companyName;

    public static FenceVo mock() {
        FenceVo vo = new FenceVo();
        return vo;
    }
}
