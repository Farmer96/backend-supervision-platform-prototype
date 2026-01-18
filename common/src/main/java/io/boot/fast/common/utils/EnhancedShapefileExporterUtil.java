package io.boot.fast.common.utils;

import org.geotools.data.DataStore;
import org.geotools.data.DataStoreFinder;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.data.simple.SimpleFeatureStore;
import org.geotools.feature.DefaultFeatureCollection;
import org.geotools.feature.simple.SimpleFeatureBuilder;
import org.geotools.feature.simple.SimpleFeatureTypeBuilder;
import org.geotools.referencing.crs.DefaultGeographicCRS;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Polygon;
import org.opengis.feature.simple.SimpleFeatureType;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class EnhancedShapefileExporterUtil {

    private static final AtomicInteger counter = new AtomicInteger(0);
    public static String generateUniqueFilename(String prefix, String suffix) {
        String dateStr = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        int sequence = counter.incrementAndGet();
        return String.format("%s_%s_%03d%s", prefix, dateStr, sequence, suffix);
    }

    public static Path createAutoNamedDirectory(Path baseDir, String... subdirs) throws IOException {
        Path fullPath = Paths.get(baseDir.toString(), subdirs);
        if (!Files.exists(fullPath)) {
            Files.createDirectories(fullPath);
        }
        return fullPath;
    }

    public static File ensureUniqueFile(Path directory, String filename) {
        File file = directory.resolve(filename).toFile();
        while (file.exists()) {
            int lastDot = filename.lastIndexOf('.');
            String baseName = lastDot != -1 ? filename.substring(0, lastDot) : filename;
            String extension = lastDot != -1 ? filename.substring(lastDot) : "";
            filename = baseName + "_" + (new Date().getTime() % 10000) + extension;
            file = directory.resolve(filename).toFile();
        }
        return file;
    }

    public static SimpleFeatureCollection createPolygonData() throws Exception {
        SimpleFeatureTypeBuilder typeBuilder = new SimpleFeatureTypeBuilder();
        typeBuilder.setName("PolygonData");
        typeBuilder.setCRS(DefaultGeographicCRS.WGS84);
        typeBuilder.add("the_geom", MultiPolygon.class); // 使用MultiPolygon类型
        typeBuilder.add("name", String.class);
        typeBuilder.add("gb", Integer.class); // 添加"gb"字段
        typeBuilder.add("geometry", MultiPolygon.class); // 添加"geometry"字段

        SimpleFeatureType featureType = typeBuilder.buildFeatureType();
        SimpleFeatureBuilder featureBuilder = new SimpleFeatureBuilder(featureType);
        GeometryFactory geometryFactory = new GeometryFactory();

        DefaultFeatureCollection collection = new DefaultFeatureCollection(null, featureType);


        // 添加重庆的示例数据
        Coordinate[] coordinates = new Coordinate[]{
                new Coordinate(106.998066, 29.716349),
                new Coordinate(106.981676, 29.657054),
                new Coordinate(106.97286, 29.641624),
                new Coordinate(106.952501, 29.576503),
                new Coordinate(106.941938, 29.499912),
                new Coordinate(106.930149, 29.461407),
                new Coordinate(106.929844, 29.410446),
                new Coordinate(106.927794, 29.404454),
                new Coordinate(106.917936, 29.404026),
                new Coordinate(106.998066, 29.716349) // 闭合多边形
        };
        Polygon polygon = geometryFactory.createPolygon(coordinates);
        featureBuilder.add(polygon);
        featureBuilder.add("重庆");
        featureBuilder.add(156500113);
        collection.add(featureBuilder.buildFeature(null)); // 使用 null 让 GeoTools 自动生成 FID

        return collection;
    }

    public static String exportData(SimpleFeatureCollection features, Path outputDir, String filenamePrefix) {
        try {
            System.out.println("开始导出数据...");
            if (features == null || features.isEmpty()) {
                System.err.println("没有要导出的数据");
                return null;
            }

            String shpFilename = generateUniqueFilename(filenamePrefix, ".shp");
            File outputFile = ensureUniqueFile(outputDir, shpFilename);

            Map<String, Object> params = new HashMap<>();
            params.put("url", outputFile.toURI().toURL());
            params.put("create spatial index", Boolean.TRUE);
            params.put("charset", "UTF-8");
            params.put("type", "SHAPEFILE"); // 显式指定为Shapefile类型
            params.put("SHAPE_ENCODING", "UTF-8");
            DataStore dataStore = DataStoreFinder.getDataStore(params);
            dataStore.createSchema(features.getSchema());

            String typeName = dataStore.getTypeNames()[0];
            SimpleFeatureStore featureStore = (SimpleFeatureStore) dataStore.getFeatureSource(typeName);
            featureStore.addFeatures(features);
           // featureStore.forceSchemaValidation(); // 强制schema校验

            dataStore.dispose();

            if (!outputFile.exists()) {
                throw new IOException("SHP文件未生成: " + outputFile.getPath());
            }

            System.out.println("数据导出完成，路径: " + outputFile.getAbsolutePath());
            return outputFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String packShapefiles(File shpFile, File zipFile) throws IOException {
        if (!shpFile.exists()) {
            throw new IOException("SHP文件不存在: " + shpFile.getPath());
        }

        File parentDir = shpFile.getParentFile();
        String baseName = shpFile.getName().replace(".shp", "");

        File[] filesToZip = parentDir.listFiles((dir, name) -> name.startsWith(baseName));
        if (filesToZip == null || filesToZip.length == 0) {
            throw new IOException("未找到相关SHP文件: " + parentDir);
        }

        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile))) {
            for (File file : filesToZip) {
                String relativePath = file.getName();
                if (file.isDirectory()) {
                    continue; // 跳过目录
                }

                try (FileInputStream fis = new FileInputStream(file)) {
                    ZipEntry entry = new ZipEntry(relativePath);
                    zos.putNextEntry(entry);

                    byte[] buffer = new byte[1024];
                    int length;
                    while ((length = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, length);
                    }
                    zos.closeEntry();
                }
            }
            return zipFile.getAbsolutePath();
        }
    }

    public static void cleanTempFiles(Path tempDir) {
        try {
            Files.walk(tempDir)
                    .sorted((a, b) -> -a.compareTo(b))
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            System.err.println("删除文件失败: " + path);
                        }
                    });
            System.out.println("临时文件清理完成: " + tempDir);
        } catch (IOException e) {
            System.err.println("清理文件时出错: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        try {
            Path baseDir = Paths.get("d:/gis_exports");
            Path outputDir = createAutoNamedDirectory(
                    baseDir,
                    "project_x",
                    "polygons",
                    new SimpleDateFormat("yyyyMMdd").format(new Date())
            );

            SimpleFeatureCollection polygonData = createPolygonData();
            String exportPath = exportData(polygonData, outputDir, "polygon_data");

            if (exportPath != null) {
                File shpFile = new File(exportPath);
                String filename = generateUniqueFilename("polygon_data", ".zip");
                File zipFile = ensureUniqueFile(outputDir, filename);
                String zipPath = packShapefiles(shpFile, zipFile);
                System.out.println("SHP文件已打包至: " + zipPath);
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("导出失败: " + e.getMessage());
        }
    }
}