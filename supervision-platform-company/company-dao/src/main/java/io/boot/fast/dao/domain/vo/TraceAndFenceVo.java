package io.boot.fast.dao.domain.vo;

import com.alibaba.fastjson.JSON;
import io.boot.fast.common.domain.geo.CaPoint;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author qq
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TraceAndFenceVo {

    /**
     * 轨迹
     */
    @ApiModelProperty("轨迹")
    private List<CaPoint> trace;

    /**
     * 围栏
     */
    @ApiModelProperty("围栏")
    private List<List<CaPoint>> fence;

    /**
     * 围栏边框经纬度(会有多个多边形)
     */
    @ApiModelProperty("围栏")
    private List<String> boarder;

    public TraceAndFenceVo(List<CaPoint> trace, List<List<CaPoint>> fence) {
        this.trace = trace;
        this.fence = fence;
        this.boarder = fence.stream().map(JSON::toJSONString).collect(Collectors.toList());
    }

}
