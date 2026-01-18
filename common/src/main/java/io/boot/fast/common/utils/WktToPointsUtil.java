package io.boot.fast.common.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.domain.geo.ConvexHull;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WktToPointsUtil {

    /**
     * 将 WKT 格式的 POLYGON/MULTIPOLYGON 转换为 JSON 二维数组
     * 返回格式: [[{"lat": y1, "lng": x1}, ...], [{"lat": y2, "lng": x2}, ...]]
     */
    public static String convertPolygonToJson(String wktPolygon) {
        if (StringUtils.isBlank(wktPolygon)) {
            return null;
        }

        String trimmed = wktPolygon.trim().toUpperCase();

        // 验证格式
        if (!trimmed.startsWith("POLYGON") && !trimmed.startsWith("MULTIPOLYGON")) {
            throw new IllegalArgumentException("Unsupported WKT format, only POLYGON and MULTIPOLYGON are supported");
        }

        // 提取所有的环（ring）- 匹配最内层括号内的坐标
        List<String> rings = extractRings(wktPolygon);

        if (rings.isEmpty()) {
            throw new IllegalArgumentException("Invalid WKT format: no valid coordinates found");
        }

        // 构建二维数组 JSON
        List<String> ringJsons = new ArrayList<>();
        for (String ring : rings) {
            List<String> points = parseCoordinates(ring);
            if (!points.isEmpty()) {
                ringJsons.add("[" + String.join(",", points) + "]");
            }
        }

        if (ringJsons.isEmpty()) {
            throw new IllegalArgumentException("Invalid WKT format: no valid coordinates found");
        }

        return "[" + String.join(",", ringJsons) + "]";
    }

    /**
     * 提取所有的环（最内层括号内的坐标序列）
     */
    private static List<String> extractRings(String wktPolygon) {
        List<String> rings = new ArrayList<>();

        // 匹配最内层括号内的内容（坐标序列）
        // 模式: 匹配 (coords) 其中 coords 不包含括号
        Pattern pattern = Pattern.compile("\\(([^()]+)\\)");
        Matcher matcher = pattern.matcher(wktPolygon);

        while (matcher.find()) {
            String ringCoords = matcher.group(1).trim();
            if (StringUtils.isNotBlank(ringCoords)) {
                rings.add(ringCoords);
            }
        }

        return rings;
    }

    /**
     * 解析单个环的坐标字符串
     */
    private static List<String> parseCoordinates(String coordinatesStr) {
        List<String> points = new ArrayList<>();
        String[] coordinatePairs = coordinatesStr.split(",");

        for (String pair : coordinatePairs) {
            pair = pair.trim();
            if (StringUtils.isBlank(pair)) {
                continue;
            }
            String[] coords = pair.split("\\s+");

            if (coords.length >= 2) {
                String lngStr = coords[0].trim();
                String latStr = coords[1].trim();

                // 格式化为目标格式，WKT是(lng lat)顺序，转换为{"lat":, "lng":}
                // 保持原始小数位数不变
                String point = "{\"lat\": " + latStr + ", \"lng\": " + lngStr + "}";
                points.add(point);
            }
        }

        return points;
    }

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
//            log.error("解析多边形环数据失败", e);
        }
        return rings;
    }

    /**
     * 将给定的 JSON 字符串（二维数组格式）转换为 JSONArray
     * 输入格式示例：[[{"lat": 29.50996564847585, "lng": 106.5984986541106}, ...]]
     */
    public static JSONArray convertJsonStringToJsonArray(String jsonData) {
        if (StringUtils.isBlank(jsonData)) {
            return null;
        }
        try {
            return JSON.parseArray(jsonData);
        } catch (Exception e) {
            // 如果解析失败，可以记录日志或返回 null
            // log.error("JSON 解析失败: " + jsonData, e);
            return null;
        }
    }

    public static void main(String[] args) throws JsonProcessingException {
        // 测试用例1: POLYGON
        String polygon = "POLYGON((106.4405909102811 29.50973363144697,106.4399166967028 29.50969657390648,106.4396885009235 29.50968403270755,106.4395511197497 29.50967615851341,106.4393596054339 29.50966207922942,106.4392214531162 29.50930642636188,106.4390873195352 29.50890258698891,106.4389528321472 29.50849768239751,106.4389521005133 29.50849564471362,106.4388731021893 29.50829121148652,106.4388703472034 29.50828536752113,106.4388242175304 29.50820334263583,106.4388216239457 29.50819926054409,106.4387873752947 29.50815125885909,106.4387849507155 29.50814815689513,106.4387615616835 29.50812078818543,106.4387576639582 29.50811676356849,106.4386654027512 29.5080326587675,106.438662258744 29.50803004387769,106.4386588905506 29.50802772489015,106.4386553259299 29.50802572091679,106.4384158956809 29.50790507805779,106.4381825933966 29.50778752292599,106.4381523029156 29.50775820477694,106.4381409005671 29.50774423752616,106.4380993452012 29.50767176108295,106.4380769396167 29.50763268364875,106.4379987847482 29.50767749481784,106.4380645874848 29.50779226094244,106.438066554441 29.50779538707358,106.4380687708959 29.50779834155161,106.4380841842089 29.50781722201371,106.4380877503049 29.50782110273311,106.4381248681479 29.50785702908411,106.4381282835843 29.50786001678807,106.4381319822867 29.50786264570083,106.4381359267191 29.50786488914325,106.4383753569691 29.50798553200224,106.4386092733232 29.50810339654879,106.4386948973539 29.50818145093689,106.4387151827754 29.50820518795222,106.4387468804616 29.50824961429615,106.4387902354872 29.50832670547788,106.4388676760998 29.50852710763252,106.4390018221628 29.50893098458819,106.4391363095518 29.50933588917979,106.4391370697821 29.50933800067314,106.4392859328722 29.50972122685224,106.4392878210195 29.50972543536383,106.4392901296585 29.50972942871535,106.4392928345807 29.50973316503254,106.4392959074223 29.50973660513641,106.4392993159616 29.50973971295405,106.4393030244565 29.50974245589688,106.4393069940199 29.50974480520245,106.439311183027 29.50974673623593,106.4393155475517 29.50974822874852,106.4393200418278 29.50974926708976,106.4393246187283 29.50974984037158,106.4395448768643 29.50976603277388,106.4395456018747 29.50976608019804,106.4396833986077 29.50977397821054,106.4396835043386 29.50977398414598,106.4399117525933 29.50978652822886,106.4405950633242 29.50982408578612,106.4405995562771 29.50982410832181,106.4406040291247 29.50982368315435,106.4406084373667 29.50982281451374,106.4406127371452 29.5098215110421,106.4407489560352 29.5097726751979,106.4407913584483 29.50975747350568,106.4407609550639 29.50967266867948,106.4405909102811 29.50973363144697))";
        System.out.println("POLYGON: " + convertPolygonToJson(polygon));

        // 测试用例2: MULTIPOLYGON 单环
        String multiSingle = "MULTIPOLYGON (((106.49347458425855 29.61847670002896, 106.49561257897652 29.618720362238797, 106.49554739621071 29.618369035143918, 106.49552132310441 29.618091372541187, 106.4954626586152 29.617768376306138, 106.4954300672323 29.617082714200713, 106.49543658550888 29.616306380401248, 106.49540399412598 29.61592104461595, 106.49535184791335 29.615722709446327, 106.49526059204125 29.61555270756175, 106.49514326306281 29.615428039330812, 106.49496726959516 29.61533170468312, 106.49473261163834 29.615224036438512, 106.4945500998941 29.61515603538266, 106.49438714297963 29.61513336835385, 106.49416552157594 29.61515603538266, 106.49396997327857 29.61520136942499, 106.49375487015146 29.61529770419725, 106.49359843151355 29.615422372589382, 106.49343547459907 29.615666042183328, 106.49337681010985 29.616040045530397, 106.49340940149276 29.616822048044344, 106.49347458425855 29.61847670002896)))";
        System.out.println("MULTIPOLYGON单环: " + convertPolygonToJson(multiSingle));

        // 测试用例3: MULTIPOLYGON 多环
        String multiDouble = "MULTIPOLYGON (((106.49966042873223 29.621695260319086, 106.50016233602872 29.621610264449714, 106.50048824985782 29.621593265267393, 106.50093149266525 29.621661261980023, 106.50109444957951 29.621587598872395, 106.5011009678563 29.621406274071035, 106.50117918717513 29.61953067651342, 106.50114007751563 29.619281349738344, 106.50095756577139 29.61924735058483, 106.50042958536852 29.619185018773635, 106.49885216243638 29.618992356567958, 106.49836980996957 29.61892435805447, 106.49815470684246 29.6189583573169, 106.49812863373614 29.61909435425207, 106.49808300580003 29.621933248371647, 106.49825899926765 29.621955913871204, 106.4985458034372 29.621944581122023, 106.498734833458 29.62192191562002, 106.49901511935082 29.62185958546297, 106.49934755145648 29.621774589732354, 106.49966042873223 29.621695260319086), (106.5003022958561 29.62141198189437, 106.50000248376949 29.62145481219244, 106.49958131917134 29.62151191925659, 106.49904594044511 29.621583303086823, 106.49871043644328 29.621618995001825, 106.4985248384848 29.621640410150974, 106.49837506391765 29.621620874337793, 106.4983820708245 29.621340598064137, 106.49837493244144 29.61944178818152, 106.4983820708245 29.619334712436228, 106.49853911525088 29.619277605372133, 106.49931719899973 29.619334712436228, 106.50063066147487 29.61947748009652, 106.50088050488057 29.619556002309764, 106.5009590270937 29.619727323502218, 106.50091619679563 29.620691005209437, 106.50093047356171 29.621319182915045, 106.50090192002972 29.621419120277437, 106.50078770590142 29.62141198189437, 106.50051644734663 29.621390566745276, 106.5003022958561 29.62141198189437)))";
        String s = convertPolygonToJson(polygon);
        System.out.println("MULTIPOLYGON多环: " + s);

        System.out.println(parsePolygonRings(s));
        calFenceArea(s);
        JSONArray jsonArray = convertJsonStringToJsonArray(s);
        for (int i = 0; i < jsonArray.size(); i++) {
            System.out.println(jsonArray.getString(i));
        }

    }

    private static void calFenceArea(String pointsData) {
        if (StringUtils.isBlank(pointsData)) {
            return;
        }
        //更新围栏表数据
        double mEare = 0.0, mLength = 0.0;
        List<List<CaPoint>> geolists = WktToPointsUtil.parsePolygonRings(pointsData);
        if (!geolists.isEmpty()) {
            // 计算面积：外环面积 - 所有内环面积之和
            mEare = ConvexHull.calculatePolygonArea(geolists);
            // 周长/距离只计算外环（第一个环）
            List<CaPoint> exteriorRing = geolists.get(0);
            mLength = ConvexHull.longestDistance(exteriorRing);
        }
        BigDecimal bigDecimal = BigDecimal.valueOf(mEare / 10);
        BigDecimal bigDecimal1 = BigDecimal.valueOf(mLength);
        return;
    }

}
