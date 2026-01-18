package io.boot.fast.common.utils;

import com.fasterxml.jackson.databind.JsonNode;
import org.geotools.geojson.geom.GeometryJSON;
import org.locationtech.jts.geom.Geometry;

import java.io.StringReader;

public class GeometryUtils {

    /**
     * 使用GeoTools解析GeoJSON
     */
    public static Geometry parseWithGeoTools(JsonNode geometryNode) {
        try {
            String geoJsonString = geometryNode.toString();
            GeometryJSON geometryJSON = new GeometryJSON(15); // 15位小数精度

            StringReader reader = new StringReader(geoJsonString);
            return geometryJSON.read(reader);
        } catch (Exception e) {
            throw new RuntimeException("GeoTools解析失败: " + e.getMessage(), e);
        }
    }
}