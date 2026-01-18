package io.boot.fast.services.domain.vo.dashboard;

import io.boot.fast.common.domain.geo.CaPoint;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author qq
 */
@Data
public class FenceDetailVo {
    /**
     * 围栏编码
     */
    @ApiModelProperty("围栏编码")
    private String code;

    /**
     * 围栏名称
     */
    @ApiModelProperty("围栏名称")
    private String name;
    /**
     * 围栏面积（㎡）
     */
    @ApiModelProperty("围栏面积（㎡）")
    private Double area;

    /**
     * 边框经纬度(会有多个多边形)
     */
    private List<String> boarder;

    /**
     * 围栏
     */
    private List<List<CaPoint>> fence;
    /**
     * 围栏中的车辆个数
     */
    private Integer cars;

}
