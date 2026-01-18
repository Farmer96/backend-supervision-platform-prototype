package io.boot.fast.common.utils;

import org.geotools.data.DataStore;
import org.geotools.data.DataStoreFinder;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.data.simple.SimpleFeatureIterator;
import org.geotools.data.simple.SimpleFeatureSource;
import org.opengis.feature.simple.SimpleFeature;

import java.io.File;
import java.util.*;
/**
 * @author wzg on 2025/11/20
 * 地图 shp 格式转List工具类
 *
 */
public class ShpToListConverterUtil {
    public static List<Map<String, Object>> convertShpToMapList(String shpFilePath) {
        List<Map<String, Object>> featureList = new ArrayList<>();

        try {
            // 1. 读取Shapefile
            File shpFile = new File(shpFilePath);
            Map<String, Object> params = new HashMap<>();
            params.put("url", shpFile.toURI().toURL());

            DataStore shpDataStore = DataStoreFinder.getDataStore(params);
            String typeName = shpDataStore.getTypeNames()[0];

            SimpleFeatureSource featureSource = shpDataStore.getFeatureSource(typeName);
            SimpleFeatureCollection featureCollection = featureSource.getFeatures();

            // 2. 遍历所有要素并转换为Map
            try (SimpleFeatureIterator iterator = featureCollection.features()) {
                while (iterator.hasNext()) {
                    SimpleFeature feature = iterator.next();
                    Map<String, Object> featureMap = new LinkedHashMap<>();

                    // 添加所有属性
                    feature.getProperties().forEach(property -> {
                        featureMap.put(property.getName().toString(), property.getValue());
                    });

                    // 添加几何信息
                    featureMap.put("geometry", feature.getDefaultGeometry());

                    featureList.add(featureMap);
                }
            }

            // 3. 关闭资源
            shpDataStore.dispose();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return featureList;
    }


    public static List<Map<String, Object>> convertShpToMapList(File shpFile) {
        List<Map<String, Object>> featureList = new ArrayList<>();

        try {
            // 1. 读取Shapefile
            Map<String, Object> params = new HashMap<>();
            params.put("url", shpFile.toURI().toURL());

            DataStore shpDataStore = DataStoreFinder.getDataStore(params);
            String typeName = shpDataStore.getTypeNames()[0];

            SimpleFeatureSource featureSource = shpDataStore.getFeatureSource(typeName);
            SimpleFeatureCollection featureCollection = featureSource.getFeatures();

            // 2. 遍历所有要素并转换为Map
            try (SimpleFeatureIterator iterator = featureCollection.features()) {
                while (iterator.hasNext()) {
                    SimpleFeature feature = iterator.next();
                    Map<String, Object> featureMap = new LinkedHashMap<>();

                    // 添加所有属性
                    feature.getProperties().forEach(property -> {
                        featureMap.put(property.getName().toString(), property.getValue());
                    });

                    // 添加几何信息
                    featureMap.put("geometry", feature.getDefaultGeometry());

                    featureList.add(featureMap);
                }
            }

            // 3. 关闭资源
            shpDataStore.dispose();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return featureList;
    }

    public static void main(String[] args) {
        String shpPath = "C:/Users/changan/Pictures/示例数据/示例数据/SHP/示例数据文件.shp";
        //String shpPath = "d:/gis_exports/project_x/polygons/20251121/polygon_data_20251121_185533_001.shp";
        //String shpPath = "D:/data/governmentupload/2025/12/16/e3b21c14-7c4c-4ca7-9109-1c1db17a9446/polygon_data_20251216_100145_001.shp";
        List<Map<String, Object>> features = convertShpToMapList(shpPath);

        // 打印转换结果
        features.forEach(feature -> {
            System.out.println("Feature:");
            feature.forEach((key, value) -> {
                System.out.println("  " + key + ": " + value);
            });
            System.out.println();
        });
    }
}
