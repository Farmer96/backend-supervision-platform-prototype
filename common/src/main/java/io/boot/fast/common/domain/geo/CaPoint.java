package io.boot.fast.common.domain.geo;

import io.boot.fast.common.utils.GeoConverterUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

/**
 * 点
 *
 * @author qq
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("地图点")
public class CaPoint {

    @ApiModelProperty("经度")
    private Double lng;

    @ApiModelProperty("纬度")
    private Double lat;

    public CaPoint convert2WGS84() {
        Double[] doubles = GeoConverterUtil.GCJ02ToWGS84(lng, lat);
        this.lng = doubles[0];
        this.lat = doubles[1];
        return this;
    }

    @Override
    public String toString() {
        // 保持原始小数位数不变
        return "{lat: " + lat + ", lng: " + lng + "}";
    }

    // --- 核心逻辑：定义什么是“重复” ---
    // 你的数据中，重复点往往是纬度相同（经度不同），所以这里只比较纬度
    // 如果需要完全坐标重复，请同时比较 lng
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CaPoint)) return false;
        CaPoint point = (CaPoint) o;

        // 如果要严格相等，使用下面这行：
        return Double.compare(point.lat, lat) == 0 && Double.compare(point.lng, lng) == 0;
    }

    @Override
    public int hashCode() {
        // 只纬度作为哈希key
        // 严格模式：
        return Objects.hash(lat, lng);
    }

}
