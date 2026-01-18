package io.boot.fast.common.utils.geoJson;

import com.alibaba.fastjson.JSON;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.domain.geo.Feature;
import io.boot.fast.common.domain.geo.FeatureCollection;
import io.boot.fast.common.domain.geo.Geometry;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GeoJSONParserUtil {
    public static void main(String[] args) {
        String jsonString = "{\n" +
                "  \"type\": \"FeatureCollection\",\n" +
                "  \"name\": \"示例数据文件\",\n" +
                "  \"crs\": { \"type\": \"name\", \"properties\": { \"name\": \"urn:ogc:def:crs:EPSG::4490\" } },\n" +
                "  \"features\": [\n" +
                "    {\n" +
                "      \"type\": \"Feature\",\n" +
                "      \"properties\": { \"id\": 1 },\n" +
                "      \"geometry\": {\n" +
                "        \"type\": \"MultiPolygon\",\n" +
                "        \"coordinates\": [ [ [ [ 106.49347458425855, 29.61847670002896 ], [ 106.49561257897652, 29.618720362238797 ], [ 106.495547396210711, 29.618369035143918 ], [ 106.495521323104413, 29.618091372541187 ], [ 106.495462658615196, 29.617768376306138 ], [ 106.495430067232306, 29.617082714200713 ], [ 106.495436585508884, 29.616306380401248 ], [ 106.495403994125979, 29.615921044615948 ], [ 106.495351847913355, 29.615722709446327 ], [ 106.495260592041248, 29.615552707561751 ], [ 106.495143263062815, 29.615428039330812 ], [ 106.494967269595165, 29.615331704683118 ], [ 106.494732611638341, 29.615224036438512 ], [ 106.494550099894099, 29.615156035382661 ], [ 106.494387142979633, 29.615133368353849 ], [ 106.494165521575937, 29.615156035382661 ], [ 106.493969973278567, 29.615201369424991 ], [ 106.493754870151463, 29.61529770419725 ], [ 106.493598431513547, 29.615422372589382 ], [ 106.493435474599067, 29.615666042183328 ], [ 106.493376810109851, 29.616040045530397 ], [ 106.493409401492755, 29.616822048044344 ], [ 106.49347458425855, 29.61847670002896 ] ] ] ]\n" +
                "      }\n" +
                "    },\n" +
                "    {\n" +
                "      \"type\": \"Feature\",\n" +
                "      \"properties\": { \"id\": 2 },\n" +
                "      \"geometry\": {\n" +
                "        \"type\": \"MultiPolygon\",\n" +
                "        \"coordinates\": [ [ [ [ 106.495847236933344, 29.621094621305986 ], [ 106.495703834848655, 29.621066289188718 ], [ 106.495364884466596, 29.621083288460056 ], [ 106.494471880575304, 29.621111620572719 ], [ 106.494484917128318, 29.623349832292831 ], [ 106.495879828316276, 29.623332833403822 ], [ 106.495958047635327, 29.62181425441554 ], [ 106.495905901422645, 29.621224948943222 ], [ 106.495847236933344, 29.621094621305986 ] ] ], [ [ [ 106.494393661256311, 29.621094621305986 ], [ 106.492953122132235, 29.621066289188718 ], [ 106.492757573834865, 29.621117286994206 ], [ 106.492659799686237, 29.621202283279217 ], [ 106.492640244856489, 29.621338277186396 ], [ 106.49261417175012, 29.621621597236469 ], [ 106.492659799686237, 29.623327167106879 ], [ 106.494400179532875, 29.623361164883875 ], [ 106.494393661256311, 29.621094621305986 ] ] ] ]\n" +
                "      }\n" +
                "    },\n" +
                "    {\n" +
                "      \"type\": \"Feature\",\n" +
                "      \"properties\": { \"id\": 3 },\n" +
                "      \"geometry\": {\n" +
                "        \"type\": \"MultiPolygon\",\n" +
                "        \"coordinates\": [ [ [ [ 106.499660428732227, 29.621695260319086 ], [ 106.500162336028723, 29.621610264449714 ], [ 106.500488249857824, 29.621593265267393 ], [ 106.500931492665245, 29.621661261980023 ], [ 106.501094449579512, 29.621587598872395 ], [ 106.501100967856303, 29.621406274071035 ], [ 106.501179187175126, 29.619530676513421 ], [ 106.501140077515629, 29.619281349738344 ], [ 106.500957565771387, 29.619247350584828 ], [ 106.500429585368522, 29.619185018773635 ], [ 106.498852162436378, 29.618992356567958 ], [ 106.498369809969574, 29.618924358054471 ], [ 106.498154706842456, 29.618958357316899 ], [ 106.498128633736144, 29.61909435425207 ], [ 106.498083005800027, 29.621933248371647 ], [ 106.498258999267648, 29.621955913871204 ], [ 106.498545803437196, 29.621944581122023 ], [ 106.498734833458002, 29.621921915620021 ], [ 106.499015119350815, 29.621859585462971 ], [ 106.499347551456481, 29.621774589732354 ], [ 106.499660428732227, 29.621695260319086 ] ], [ [ 106.500302295856102, 29.621411981894369 ], [ 106.500002483769492, 29.621454812192439 ], [ 106.499581319171341, 29.621511919256591 ], [ 106.499045940445114, 29.621583303086823 ], [ 106.498710436443275, 29.621618995001825 ], [ 106.498524838484798, 29.621640410150974 ], [ 106.498375063917649, 29.621620874337793 ], [ 106.498382070824505, 29.621340598064137 ], [ 106.498374932441436, 29.619441788181518 ], [ 106.498382070824505, 29.619334712436228 ], [ 106.498539115250878, 29.619277605372133 ], [ 106.499317198999734, 29.619334712436228 ], [ 106.500630661474872, 29.619477480096521 ], [ 106.50088050488057, 29.619556002309764 ], [ 106.5009590270937, 29.619727323502218 ], [ 106.500930473561709, 29.620691005209437 ], [ 106.500901920029719, 29.621319182915045 ], [ 106.500930473561709, 29.621319182915045 ], [ 106.500787705901416, 29.621419120277437 ], [ 106.500516447346627, 29.621390566745276 ], [ 106.500302295856102, 29.621411981894369 ] ] ] ]\n" +
                "      }\n" +
                "    }\n" +
                "  ]\n" +
                "}";

        System.out.println("坐标数据为"+getjsonStingList(jsonString));


    }

    public static List<Map<String, Object>> getjsonStingList(String jsonString) {
        List<Map<String, Object>> caPointlist = new ArrayList<>();
        try {
            FeatureCollection featureCollection = JSON.parseObject(jsonString, FeatureCollection.class);
            for (Feature feature : featureCollection.getFeatures()) {
                Geometry geometry = feature.getGeometry();
                Map<String, Object> properties = feature.getProperties();
                Map<String, Object> featureMap = new HashMap<>();
                featureMap.put("geometry", geometry);
                featureMap.put("id", properties.get("id"));
                caPointlist.add(featureMap);
               // System.out.println("坐标数组集合"+ JSON.toJSONString(getCaPointList(JSON.toJSONString(geometry))));
            }
            return caPointlist;
        } catch (Exception e) {
            System.err.println("解析GeoJSON数据时发生错误:");
            e.printStackTrace();
        }
        return caPointlist;
    }

    /**
     * 从GeoJSON几何字符串中提取坐标点列表
     * @param geometryString GeoJSON几何对象的JSON字符串
     * @return CaPoint坐标点列表
     */
    public static List<CaPoint> getCaPointList(String geometryString) {
        List<CaPoint> caPointList = new ArrayList<>();

        try {
            // 解析GeoJSON几何对象
            Geometry geometry = JSON.parseObject(geometryString, Geometry.class);

            if (geometry == null) {
                System.err.println("警告: 输入的GeoJSON字符串无法解析为几何对象");
                return caPointList;
            }

            // 验证几何类型
            if (!"MultiPolygon".equals(geometry.getType())) {
                System.err.println("错误: 仅支持MultiPolygon类型的几何对象");
                return caPointList;
            }

            // 安全地转换坐标数据
            List<List<List<List<Object>>>> coordinates = convertToMultiPolygonCoordinates(geometry.getCoordinates());

            // 提取所有坐标点
            extractPointsFromCoordinates(coordinates, caPointList);

        } catch (Exception e) {
            System.err.println("解析GeoJSON数据时发生异常: " + e.getMessage());
            // 可以选择记录更详细的日志
        }

        return caPointList;
    }

    /**
     * 安全地将坐标对象转换为MultiPolygon坐标结构
     */
    @SuppressWarnings("unchecked")
    public static List<List<List<List<Object>>>> convertToMultiPolygonCoordinates(Object coordinates) {
        if (coordinates instanceof List) {
            return (List<List<List<List<Object>>>>) coordinates;
        }
        throw new IllegalArgumentException("无效的坐标数据结构");
    }

    /**
     * 从MultiPolygon坐标中提取所有点
     */
    public static void extractPointsFromCoordinates(List<List<List<List<Object>>>> coordinates,
                                                    List<CaPoint> resultList) {
        for (List<List<List<Object>>> polygon : coordinates) {
            for (List<List<Object>> ring : polygon) {
                for (List<Object> point : ring) {
                    if (isValidCoordinate(point)) {
                        CaPoint caPoint = createCaPoint(point);
                        resultList.add(caPoint);
                    }
                }
            }
        }
    }

    /**
     * 验证坐标点是否有效
     */
    private static boolean isValidCoordinate(List<Object> point) {
        return point != null && point.size() >= 2 &&
                point.get(0) != null && point.get(1) != null;
    }

    /**
     * 创建CaPoint对象
     */
    private static CaPoint createCaPoint(List<Object> point) {
        CaPoint caPoint = new CaPoint();

        // 安全处理经度值
        Object lngObj = point.get(0);
        if (lngObj instanceof BigDecimal) {
            caPoint.setLng(((BigDecimal) lngObj).doubleValue());
        } else if (lngObj instanceof Double) {
            caPoint.setLng((Double) lngObj);
        } else {
            // 其他类型处理或默认值
            caPoint.setLng(0.0);
        }

        // 安全处理纬度值
        Object latObj = point.get(1);
        if (latObj instanceof BigDecimal) {
            caPoint.setLat(((BigDecimal) latObj).doubleValue());
        } else if (latObj instanceof Double) {
            caPoint.setLat((Double) latObj);
        } else {
            caPoint.setLat(0.0);
        }
        return caPoint;
    }
}
