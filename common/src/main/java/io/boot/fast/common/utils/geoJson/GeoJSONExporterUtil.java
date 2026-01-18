package io.boot.fast.common.utils.geoJson;

import com.alibaba.fastjson.JSON;
import io.boot.fast.common.domain.geo.CRS;
import io.boot.fast.common.domain.geo.Feature;
import io.boot.fast.common.domain.geo.FeatureCollection;
import io.boot.fast.common.domain.geo.Geometry;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class GeoJSONExporterUtil {

    public static void main(String[] args) {
        // 输入的 GeoJSON 数据
        List<double[]> coordinates = new ArrayList<>();
        coordinates.add(new double[]{106.594382, 29.387507});
        coordinates.add(new double[]{106.594514, 29.387453});
        coordinates.add(new double[]{106.594726, 29.387367});
        coordinates.add(new double[]{106.594944, 29.387293});
        coordinates.add(new double[]{106.595021, 29.387271});
        coordinates.add(new double[]{106.595126, 29.387251});
        coordinates.add(new double[]{106.595249, 29.387236});
        coordinates.add(new double[]{106.595368, 29.387231});
        coordinates.add(new double[]{106.595592, 29.387238});
        coordinates.add(new double[]{106.595748, 29.387262});
        coordinates.add(new double[]{106.595885, 29.387296});

        // 添加第一个点闭合多边形
        coordinates.add(new double[]{106.594382, 29.387507});
        List<List<double[]>> list = new ArrayList<>();
        list.add(coordinates);
        // 将 GeoJSON 内容写入文件
        try {
            FeatureCollection featureCollection = new FeatureCollection();
            List<Feature> featureList = new ArrayList<>();

            featureCollection.setName("genJson数据");
            featureCollection.setType("FeatureCollection");
            featureCollection.setCrs(new CRS("name",new HashMap<>()));
            featureList.add(createFeatures(list, "1"));
            featureCollection.setFeatures(featureList);
            File outputFile = new File("output.geojson");
            FileWriter writer = new FileWriter(outputFile);
            writer.write(JSON.toJSONString(featureCollection));
            writer.close();
            System.out.println("GeoJSON 文件已导出到：" + outputFile.getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static Object createCoordinates(List<List<double[]>> pointList) {
        // 这里需要根据你的实际数据创建多边形的坐标点
        List<List<List<double[]>>> coordinates = new ArrayList<>();
        List<List<double[]>> polygon = new ArrayList<>(pointList);
        coordinates.add(polygon);
        return coordinates;
    }

    public static Feature createFeatures(List<List<double[]>> pointList, String name) {
        Feature feature = new Feature();
        feature.setType("Feature");
        Map<String, Object> properties = new HashMap<>();
        properties.put("id", name);
        feature.setProperties(properties);
        Geometry geometry = new Geometry();
        geometry.setType("MultiPolygon");
        geometry.setCoordinates(createCoordinates(pointList));
        feature.setGeometry(geometry);
        return feature;
    }

}
