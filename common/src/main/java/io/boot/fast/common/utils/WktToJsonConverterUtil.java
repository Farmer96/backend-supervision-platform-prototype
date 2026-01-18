package io.boot.fast.common.utils;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.boot.fast.common.domain.geo.CaPoint;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
public class WktToJsonConverterUtil {

    public static void main(String[] args) {
        // 原始JSON字符串
        String jsonString = "{"
                + "\"fenceData\":\"MULTIPOLYGON ((( 106.49966 29.621695, 106.500162 29.62161, 106.500488 29.621593, 106.500931 29.621661, 106.501094 29.621588, 106.501101 29.621406, 106.501179 29.619531, 106.50114 29.619281, 106.500958 29.619247, 106.50043 29.619185, 106.498852 29.618992, 106.49837 29.618924, 106.498155 29.618958, 106.498129 29.619094, 106.498083 29.621933, 106.498259 29.621956, 106.498546 29.621945, 106.498735 29.621922, 106.499015 29.62186, 106.499348 29.621775, 106.49966 29.621695)), ((106.500302 29.621412, 106.500516 29.621391, 106.500788 29.621412, 106.500902 29.621419, 106.50093 29.621319, 106.500916 29.620691, 106.500959 29.619727, 106.500881 29.619556, 106.500631 29.619477, 106.499317 29.619335, 106.498539 29.619278, 106.498382 29.619335, 106.498375 29.619442, 106.498382 29.621341, 106.498375 29.621621, 106.498525 29.62164, 106.49871 29.621619, 106.499046 29.621583, 106.499581 29.621512, 106.500002 29.621455, 106.500302 29.621412)))\""
                + "}";

        // 解析JSON字符串
        JSONObject jsonObject = JSON.parseObject(jsonString);
        String fenceData = jsonObject.getString("fenceData");

        // 将WKT格式的MULTILINESTRING转换为List<List<CaPoint>>
        List<List<CaPoint>> caPointListList = parseMultiPolygon(fenceData);

        // 打印结果
        for (int i = 0; i < caPointListList.size(); i++) {
            List<CaPoint> caPointList = caPointListList.get(i);
            System.out.println("\n线串 " + (i + 1) + ":");
            for (CaPoint point : caPointList) {
                System.out.println("  经度: " + point.getLng() + ", 纬度: " + point.getLat());
            }
        }
    }

    /**
     * 解析 MULTIPOLYGON 字符串
     */
    public static List<List<CaPoint>> parseMultiPolygon(String wkt) {
        List<List<CaPoint>> polygons = new ArrayList<>();

        // 移除 MULTIPOLYGON 前缀
        wkt = wkt.trim().replaceAll("^MULTIPOLYGON\\s*", "");

        // 移除最外层的大括号（如果有）
        if (wkt.startsWith("(") && wkt.endsWith(")")) {
            wkt = wkt.substring(1, wkt.length() - 1);
        }

        // 1. 按 ")), ((" 分割不同的多边形
        String[] polygonParts = wkt.split("\\)\\s*,\\s*\\(");

        for (String part : polygonParts) {
            // 清理每个部分的括号
            part = part.trim();
            // 移除开头和结尾可能存在的括号
            part = part.replaceAll("^\\(*", "").replaceAll("\\)*$", "");

            // 解析当前多边形的坐标环
            List<CaPoint> ring = parseCoordinateRing(part);
            if (!ring.isEmpty()) {
                polygons.add(ring);
            }
        }

        return polygons;
    }

    /**
     * 解析坐标环字符串
     * 使用正则表达式直接提取数字，避免括号干扰
     */
    private static List<CaPoint> parseCoordinateRing(String coordsStr) {
        List<CaPoint> points = new ArrayList<>();

        // 使用正则表达式匹配所有的数字（包括负数和小数）
        // 这个模式会找到所有独立的数字，忽略中间的括号和逗号
        Pattern numberPattern = Pattern.compile("-?\\d+\\.\\d+");
        Matcher matcher = numberPattern.matcher(coordsStr);

        List<Double> numbers = new ArrayList<>();
        while (matcher.find()) {
            numbers.add(Double.parseDouble(matcher.group()));
        }

        // 数字列表应该是成对出现的 (lng, lat)
        // 注意：WKT 中通常是 X(经度) 在前，Y(纬度) 在前
        for (int i = 0; i < numbers.size() - 1; i += 2) {
            double lng = numbers.get(i);
            double lat = numbers.get(i + 1);
            points.add(new CaPoint(lng, lat));
        }

        return points;
    }

}
