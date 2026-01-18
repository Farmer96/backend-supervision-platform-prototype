package io.boot.fast.services.helper;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.utils.GeoConverterUtil;
import io.boot.fast.common.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author qq
 */
@Slf4j
public class GeoHelper {

    public static List<CaPoint> parseTrace(String fileUrl) {
        return parseTrace(fileUrl, false);
    }

    public static List<CaPoint> parseTrace(String fileUrl, boolean convert2WGS84) {
        try {
            String jsonData = FileUtil.readString(new URL(fileUrl), StandardCharsets.UTF_8);
            return parseWithPoint(jsonData, convert2WGS84);
        } catch (Exception e) {
            log.error("解析服务器json文件失败，url={}", fileUrl, e);
        }
        return Collections.emptyList();
    }

    public static List<List<CaPoint>> parseFence(String fileUrl) {
        String fileUrl1 = GetFixHost(fileUrl);
        return parseFence(fileUrl1, false);
    }

    public static String GetFixHost(String oldHost) {
        String fileAddr = oldHost;
        do {
            if (null == fileAddr) break;
            int index = fileAddr.indexOf("113.204.205.26");
            if (-1 != index) {
                fileAddr = fileAddr.replace("113.204.205.26", "192.168.2.2");
            }
        } while (false);
        return fileAddr;
    }

    public static List<CaPoint> parseFenceData(String strData) {
        List<CaPoint> pointList = new ArrayList<>();
        do {
            int index = strData.indexOf("[{");
            if (-1 == index || index > 3) break;
            String tempJson = "{\"points\":" + strData + "}";
            pointList = parseWithPoint(tempJson, false);
        }
        while (false);
        return pointList;
    }

    //add hb 20250604
    //解析围栏坐标点数据或者围栏文件数据到LIST数组
    public static List<List<CaPoint>> parseFenceData(String pointsData, String fileUrl) {
        List<List<CaPoint>> fence = new ArrayList<>();
        do {
            if (null == pointsData || pointsData.isEmpty()) {
                if (fileUrl.length() > 0) {
                    fence = parseFence(fileUrl);
                }
                break;
            }
            int index = pointsData.indexOf("POLYGON");
            if (-1 == index) {
                index = pointsData.indexOf("Polygon ");
            }
            if (-1 == index) break;
            int residx = pointsData.indexOf("((", index);
            if (-1 == residx) break;
            int length = pointsData.length();
            String tempData = pointsData.substring(residx + 2, length - 1);
            if (tempData.isEmpty()) break;
            tempData = tempData.replace(", ", ",");
            //遍历坐标点
            int offset = 0;
            List<CaPoint> pointList = new ArrayList<>();
            for (int i = 0; i < tempData.length(); i++) {
                int tempidx = offset;
                if (tempData.charAt(i) == ',') {
                    String tempText = tempData.substring(tempidx, i);
                    int tempidx1 = tempText.indexOf(' ');
                    if (-1 == tempidx1) continue;
                    int tempidx2 = tempText.indexOf(',');
                    String strLon = tempText.substring(tempidx2 == -1 ? 0 : 1, tempidx1);
                    String strLat = tempText.substring(tempidx1 + 1, tempText.length());
                    try {
                        Double lng = Double.parseDouble(strLon);
                        Double lat = Double.parseDouble(strLat);
                        pointList.add(new CaPoint(lng, lat));
                        offset = i;
                    } catch (NumberFormatException e) {
                        throw new NumberFormatException("strLon:" + strLon + " strLat:" + strLat);
                    }
                }
            }
            if (pointList.isEmpty()) {
                fence = parseFence(fileUrl);
            } else {
                fence.add(pointList);
            }
        } while (false);
        if (fence.isEmpty()) {
            List<CaPoint> points = parseWithPoint(pointsData, false);
            if (!points.isEmpty()) {
                fence.add(points);
            }
        }
        if (fence.isEmpty() && pointsData != null) {
            List<CaPoint> points = parseFenceData(pointsData);
            if (!points.isEmpty()) {
                fence.add(points);
            }
        }
        return fence;
    }

    public static List<List<CaPoint>> parseFence(String fileUrl, boolean convert2WGS84) {
        List<List<CaPoint>> fence = new ArrayList<>();
        try {
            String jsonData = FileUtil.readString(new URL(fileUrl), StandardCharsets.UTF_8);
            if (jsonData.startsWith("{")) {
                List<CaPoint> points = parseWithPoint(jsonData, convert2WGS84);
                fence.add(points);
                return fence;
            }
            JSONArray jsonArray = JSON.parseArray(jsonData);
            if (Objects.isNull(jsonArray)) {
                return fence;
            }
            int size = jsonArray.size();
            for (int i = 0; i < size; i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String geom = jsonObject.getString("geom");
                if (StringUtils.isBlank(geom)) {
                    continue;
                }
                geom = geom.replaceAll("POLYGON\\(\\(", "").replaceAll("\\)\\)", "");
                String[] points = geom.split(",");
                if (points.length == 0) {
                    continue;
                }
                List<CaPoint> pointList = new ArrayList<>();
                for (String pointStr : points) {
                    String[] point = pointStr.split(" ");
                    if (point.length != 2) {
                        continue;
                    }
                    Double lng = Double.parseDouble(point[0].trim());
                    Double lat = Double.parseDouble(point[1].trim());
                    if (convert2WGS84) {
                        Double[] doubles = GeoConverterUtil.GCJ02ToWGS84(lng, lat);
                        pointList.add(new CaPoint(doubles[0], doubles[1]));
                    } else {
                        pointList.add(new CaPoint(lng, lat));
                    }
                }
                fence.add(pointList);
            }
        } catch (Exception e) {
            log.error("解析服务器json文件失败，url={}", fileUrl, e);
        }
        return fence;
    }

    private static List<CaPoint> parseWithPoint(String data, boolean convert2WGS84) {
        List<CaPoint> trace = new ArrayList<>();
        if (StringUtils.isBlank(data)) {
            return trace;
        }
        if (!data.contains("points")) {
            trace = parsePointArray(data, convert2WGS84);
            return trace;
        }
        try {
            JSONObject jsonObject = new JSONObject();
            JSONArray points= new JSONArray();
            if(data.contains("[{"))
            {
                trace = parsePointArray(data, convert2WGS84);
                return trace;
            }
            else {
                jsonObject = JSONObject.parseObject(data); //{"lat":""}
                points = jsonObject.getJSONArray("points");
            }
            //[{}]
            if (Objects.isNull(points)) {
                return trace;
            }
            int size = points.size();
            for (int i = 0; i < size; i++) {
                JSONObject point = points.getJSONObject(i);
                Double lng = point.getDouble("lng");
                Double lat = point.getDouble("lat");
                if (lng == null || lat == null || lng == 0 || lat == 0) {
                    continue;
                }
                if (convert2WGS84) {
                    Double[] doubles = GeoConverterUtil.GCJ02ToWGS84(lng, lat);
                    trace.add(new CaPoint(doubles[0], doubles[1]));
                } else {
                    trace.add(new CaPoint(lng, lat));
                }
            }
        } catch (Exception e) {
            log.error("解析字符串失败", e);
        }
        return trace;
    }

    public static List<CaPoint> parsePointArray(String jsonData, boolean convert2WGS84) {
        List<CaPoint> points = new ArrayList<>();
        try {
            if (StringUtils.isBlank(jsonData)) {
                return points;
            }

            JSONArray pointArray = JSON.parseArray(jsonData);
            if (pointArray == null || pointArray.isEmpty()) {
                return points;
            }

            for (int i = 0; i < pointArray.size(); i++) {
                JSONObject pointObj = pointArray.getJSONObject(i);
                if (pointObj == null) {
                    continue;
                }

                // 注意：您的数据中是 lat 在前，lng 在后
                Double lat = pointObj.getDouble("lat");
                Double lng = pointObj.getDouble("lng");

                if (lng != null && lat != null) {
                    // 根据参数决定是否进行坐标转换
                    if (convert2WGS84) {
                        Double[] wgs84Coord =  GeoConverterUtil.GCJ02ToWGS84(lng, lat);
                        points.add(new CaPoint(wgs84Coord[0], wgs84Coord[1]));
                    } else {
                        points.add(new CaPoint(lng, lat));
                    }
                }
            }
        } catch (Exception e) {
//        log.error("解析点数组数据失败", e);
        }
        return points;
    }

    public static String MakeFenceData(List<CaPoint> points) {
        String fenceData = "";
        do {
            if (null == points || points.size() < 1) break;
            fenceData += "[";
            int index = 0;
            for (CaPoint point : points) {
                String strTemp = "{\"lat\":" + point.getLat() + ",\"lng\":" + point.getLng() + "}";
                fenceData += strTemp;
                if (index != points.size() - 1) fenceData += ",";
                index++;
            }
            fenceData += "]";
        } while (false);
        return fenceData;
    }

    /**
     * 计算多边形面积（支持内外环）
     * 二维数组格式：[[外环点], [内环1点], [内环2点], ...]
     * 总面积 = 外环面积 - 所有内环面积之和
     *
     * @param rings 多边形环列表，第一个是外环，后续是内环
     * @return 面积（平方米）
     */
    public static double calculatePolygonArea(List<List<CaPoint>> rings) {
        if (rings == null || rings.isEmpty()) {
            return 0;
        }

        double totalArea = 0;
        for (int i = 0; i < rings.size(); i++) {
            List<CaPoint> ring = rings.get(i);
            double ringArea = calculateRingArea(ring);
            if (i == 0) {
                // 第一个环是外环，面积为正
                totalArea = Math.abs(ringArea);
            } else {
                // 后续环是内环（洞），需要减去
                totalArea -= Math.abs(ringArea);
            }
        }
        return Math.max(0, totalArea);
    }

    /**
     * 计算单个环的面积（使用Shoelace公式 + 球面近似）
     * 返回值单位：平方米
     */
    public static double calculateRingArea(List<CaPoint> points) {
        if (points == null || points.size() < 3) {
            return 0;
        }

        // 使用球面多边形面积计算（适用于地理坐标）
        double area = 0;
        int n = points.size();

        for (int i = 0; i < n; i++) {
            CaPoint p1 = points.get(i);
            CaPoint p2 = points.get((i + 1) % n);

            double lng1 = Math.toRadians(p1.getLng());
            double lat1 = Math.toRadians(p1.getLat());
            double lng2 = Math.toRadians(p2.getLng());
            double lat2 = Math.toRadians(p2.getLat());

            // 球面梯形公式
            area += (lng2 - lng1) * (2 + Math.sin(lat1) + Math.sin(lat2));
        }

        // 地球半径（米）
        double earthRadius = 6371000;
        area = Math.abs(area * earthRadius * earthRadius / 2);

        return area;
    }

    /**
     * 解析二维数组JSON字符串为多边形环列表
     * 输入格式: [[{"lat":...,"lng":...},...], [{"lat":...,"lng":...},...]]
     */
    public static List<List<CaPoint>> parsePolygonRings(String jsonData) {
        List<List<CaPoint>> rings = new ArrayList<>();
        try {
            if (StringUtils.isBlank(jsonData)) {
                return rings;
            }
            JSONArray outerArray = JSON.parseArray(jsonData);
            if (outerArray == null) {
                return rings;
            }
            for (int i = 0; i < outerArray.size(); i++) {
                JSONArray ringArray = outerArray.getJSONArray(i);
                if (ringArray == null) {
                    continue;
                }
                List<CaPoint> ring = new ArrayList<>();
                for (int j = 0; j < ringArray.size(); j++) {
                    JSONObject point = ringArray.getJSONObject(j);
                    Double lng = point.getDouble("lng");
                    Double lat = point.getDouble("lat");
                    if (lng != null && lat != null) {
                        ring.add(new CaPoint(lng, lat));
                    }
                }
                if (!ring.isEmpty()) {
                    rings.add(ring);
                }
            }
        } catch (Exception e) {
            log.error("解析多边形环数据失败", e);
        }
        return rings;
    }

    /**
     * 解析多边形围栏数据（新方法）- 专门处理List<List<CaPoint>>格式的JSON字符串
     * <p>
     * 输入格式: [[{"lat": 29.3897783482163, "lng": 106.5891173496262}, ...], ...]
     *
     * @param jsonData 多边形围栏的JSON字符串，格式为二维数组
     * @return 多边形环列表，外层List表示多个多边形，内层List表示每个多边形的坐标点
     */
    public static List<List<CaPoint>> parseFenceDataNew(String jsonData) {
        List<List<CaPoint>> rings = new ArrayList<>();

        try {
            if (StringUtils.isBlank(jsonData)) {
                return rings;
            }

            // 去除可能的空格和换行符
            String cleanJson = jsonData.trim();

            // 检查是否为有效的二维数组格式
            if (!cleanJson.startsWith("[[")) {
                log.warn("parseFenceDataNew: 输入数据不是有效的二维数组格式: {}",
                        cleanJson.length() > 100 ? cleanJson.substring(0, 100) + "..." : cleanJson);
                return rings;
            }

            // 解析JSON数组
            JSONArray outerArray = JSON.parseArray(cleanJson);
            if (outerArray == null || outerArray.isEmpty()) {
                log.warn("parseFenceDataNew: 解析JSON数组失败或数组为空");
                return rings;
            }

            // 遍历外层数组（多个多边形）
            for (int i = 0; i < outerArray.size(); i++) {
                JSONArray innerArray = outerArray.getJSONArray(i);
                if (innerArray == null || innerArray.isEmpty()) {
                    log.debug("parseFenceDataNew: 第{}个多边形数据为空", i);
                    continue;
                }

                List<CaPoint> polygonPoints = new ArrayList<>();

                // 遍历内层数组（单个多边形的坐标点）
                for (int j = 0; j < innerArray.size(); j++) {
                    JSONObject pointObj = innerArray.getJSONObject(j);
                    if (pointObj == null) {
                        log.debug("parseFenceDataNew: 第{}个多边形第{}个坐标点为空", i, j);
                        continue;
                    }

                    Double lat = pointObj.getDouble("lat");
                    Double lng = pointObj.getDouble("lng");

                    // 验证坐标有效性
                    if (lat != null && lng != null &&
                            lat >= -90 && lat <= 90 &&
                            lng >= -180 && lng <= 180) {
                        polygonPoints.add(new CaPoint(lng, lat));
                    } else {
                        log.warn("parseFenceDataNew: 第{}个多边形第{}个坐标点无效 lat={}, lng={}",
                                i, j, lat, lng);
                    }
                }

                // 如果多边形有足够多的点（至少3个点才能构成多边形）
                if (polygonPoints.size() >= 3) {
                    rings.add(polygonPoints);
                    log.debug("parseFenceDataNew: 成功解析第{}个多边形，包含{}个坐标点",
                            i, polygonPoints.size());
                } else {
                    log.warn("parseFenceDataNew: 第{}个多边形坐标点不足，只有{}个点（至少需要3个）",
                            i, polygonPoints.size());
                }
            }

            log.info("parseFenceDataNew: 成功解析{}个多边形", rings.size());

        } catch (Exception e) {
            log.error("parseFenceDataNew: 解析多边形数据失败，jsonData={}",
                    jsonData.length() > 200 ? jsonData.substring(0, 200) + "..." : jsonData, e);
        }

        return rings;
    }

    /**
     * 解析多边形围栏数据（新方法）- 重载版本，可以指定是否转换为WGS84坐标系
     *
     * @param jsonData      多边形围栏的JSON字符串
     * @param convert2WGS84 是否转换为WGS84坐标系
     * @return 多边形环列表
     */
    public static List<List<CaPoint>> parseFenceDataNew(String jsonData, boolean convert2WGS84) {
        List<List<CaPoint>> rings = parseFenceDataNew(jsonData);

        if (!convert2WGS84 || rings.isEmpty()) {
            return rings;
        }

        // 如果需要转换为WGS84坐标系
        List<List<CaPoint>> convertedRings = new ArrayList<>();

        for (List<CaPoint> polygon : rings) {
            List<CaPoint> convertedPolygon = new ArrayList<>();

            for (CaPoint point : polygon) {
                Double[] wgs84Coords = GeoConverterUtil.GCJ02ToWGS84(point.getLng(), point.getLat());
                convertedPolygon.add(new CaPoint(wgs84Coords[0], wgs84Coords[1]));
            }

            convertedRings.add(convertedPolygon);
        }

        return convertedRings;
    }

    /**
     * 验证多边形数据的有效性（辅助方法）
     *
     * @param jsonData 多边形围栏的JSON字符串
     * @return 验证结果，包含错误信息（如果有效则返回null）
     */
    public static String validateFenceData(String jsonData) {
        if (StringUtils.isBlank(jsonData)) {
            return "多边形数据为空";
        }

        String cleanJson = jsonData.trim();

        // 检查基本格式
        if (!cleanJson.startsWith("[[")) {
            return "多边形数据格式错误：不是以'[['开头";
        }

        if (!cleanJson.endsWith("]]")) {
            return "多边形数据格式错误：不是以']]'结尾";
        }

        try {
            JSONArray outerArray = JSON.parseArray(cleanJson);
            if (outerArray == null) {
                return "无法解析为JSON数组";
            }

            for (int i = 0; i < outerArray.size(); i++) {
                JSONArray innerArray = outerArray.getJSONArray(i);
                if (innerArray == null) {
                    return String.format("第%d个多边形不是有效的数组", i);
                }

                if (innerArray.size() < 3) {
                    return String.format("第%d个多边形坐标点不足（%d个点，至少需要3个）", i, innerArray.size());
                }

                for (int j = 0; j < innerArray.size(); j++) {
                    JSONObject pointObj = innerArray.getJSONObject(j);
                    if (pointObj == null) {
                        return String.format("第%d个多边形第%d个坐标点为空", i, j);
                    }

                    Double lat = pointObj.getDouble("lat");
                    Double lng = pointObj.getDouble("lng");

                    if (lat == null || lng == null) {
                        return String.format("第%d个多边形第%d个坐标点缺少lat或lng字段", i, j);
                    }

                    if (lat < -90 || lat > 90) {
                        return String.format("第%d个多边形第%d个坐标点纬度超出范围: %f", i, j, lat);
                    }

                    if (lng < -180 || lng > 180) {
                        return String.format("第%d个多边形第%d个坐标点经度超出范围: %f", i, j, lng);
                    }
                }
            }

            return null; // 验证通过

        } catch (Exception e) {
            return "JSON解析失败: " + e.getMessage();
        }
    }
}
