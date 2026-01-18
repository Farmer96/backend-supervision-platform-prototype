package io.boot.fast.services.service;

import cn.hutool.core.io.FileUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.ElectronicFenceStatusEnum;
import io.boot.fast.common.enums.FenceTypeEnum;
import io.boot.fast.common.utils.GeometryUtils;
import io.boot.fast.common.utils.WktToPointsUtil;
import io.boot.fast.dao.domain.dto.InputElectronicFenceFile;
import io.boot.fast.dao.domain.dto.InputTaskFenceDto;
import io.boot.fast.services.service.impl.ElectronicFenceServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.geotools.data.FileDataStore;
import org.geotools.data.FileDataStoreFinder;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.data.simple.SimpleFeatureIterator;
import org.geotools.data.simple.SimpleFeatureSource;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.MultiPolygon;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.io.WKTWriter;
import org.opengis.feature.simple.SimpleFeature;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ElectronicFenceImportService {


    @Resource
    ElectronicFenceServiceImpl electronicFenceService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final WKTWriter wktWriter = new WKTWriter();

    /**
     * 批量导入电子围栏文件
     */
    public R<List<InputTaskFenceDto>> importFenceFiles(List<String> fenceFileUrls, String areaCode, String areaName) {
        List<InputTaskFenceDto> allResults = new ArrayList<>();
        List<String> allErrors = new ArrayList<>();
        List<String> skippedDuplicates = new ArrayList<>(); // 记录跳过的重复围栏code

        if (fenceFileUrls == null || fenceFileUrls.isEmpty()) {
            return R.error("请提供有效的文件URL列表");
        }
        // 使用Set来跟踪所有已处理的围栏code，避免重复
        Set<String> processedFenceCodes = new HashSet<>();

        for (String fileUrl : fenceFileUrls) {
            try {
                R<List<InputTaskFenceDto>> singleFileResult = importSingleFenceFile(fileUrl, areaCode, areaName);
                if (singleFileResult.isSuccess() && singleFileResult.getData() != null) {
                    // 处理当前文件的围栏数据，跳过重复的
                    for (InputTaskFenceDto fence : singleFileResult.getData()) {
                        String fenceCode = fence.getFenceCode();
                        if (StringUtils.isNotBlank(fenceCode)) {
                            if (processedFenceCodes.contains(fenceCode)) {
                                // 如果已经存在，跳过并记录
                                skippedDuplicates.add(fenceCode);
                            } else {
                                // 如果不存在，添加并记录code
                                allResults.add(fence);
                                processedFenceCodes.add(fenceCode);
                            }
                        }
                    }
                } else {
                    allErrors.add(fileUrl + ": " + singleFileResult.getMsg());
                }
            } catch (Exception e) {
                allErrors.add(fileUrl + ": 处理失败 - " + e.getMessage());
            }
        }

        List<InputTaskFenceDto> collect = allResults.stream().filter(fence -> fence.getFenceData() != null)
                .collect(Collectors.toList());
        collect.forEach(fence -> {
            fence.setFenceData(WktToPointsUtil.convertPolygonToJson(fence.getFenceData()));
        });
        // 构建返回结果，包含跳过的重复项信息
        String resultMessage = buildResultMessage(collect.size(), skippedDuplicates, allErrors);

        if (!allErrors.isEmpty()) {
            return R.error(resultMessage);
        }

        if (!skippedDuplicates.isEmpty()) {
            return R.success(resultMessage, collect);
        }

        return R.success(collect);
    }

    /**
     * 导入单个电子围栏文件
     */
    public R<List<InputTaskFenceDto>> importSingleFenceFile(String fileUrl, String areaCode, String areaName) {
        if (StringUtils.isBlank(fileUrl)) {
            return R.error("文件URL不能为空");
        }

        try {
            String fixedUrl = electronicFenceService.GetFixHost(fileUrl);
            String fileName = getFileNameFromUrl(fileUrl);
            // 对URL进行编码处理，特别是中文文件名
            String encodedFileUrl = encodeChineseCharacters(fixedUrl);
            // 对于SHP文件，需要特殊处理，因为它是二进制文件
            if (fileName.toLowerCase().endsWith(".shp")) {
                return importShpFile(encodedFileUrl, fileName, areaCode, areaName);
            }

            // 其他文件格式按原有方式处理
            String fileContent = FileUtil.readString(new URL(encodedFileUrl), StandardCharsets.UTF_8);

            // 根据文件扩展名选择解析方式
            FileFormat format = detectFileFormat(fileName, fileContent);

            List<InputElectronicFenceFile> fenceData;

            switch (format) {
                case CONF:
                    fenceData = parseConfFormat(fileContent);
                    break;
                case WKT:
                    fenceData = parseWKTFormat(fileContent, fileName);
                    break;
                case GEOJSON:
                    fenceData = parseGeoJSONFormat(fileContent);
                    break;
                case SHP:
                    // SHP文件已经在上面的if中处理了，这里不会执行
                    return R.error("SHP文件处理异常");
                default:
                    return R.error("不支持的文件格式: " + fileName);
            }

            return processFenceData(fenceData, areaCode, areaName, format);

        } catch (Exception e) {
            e.printStackTrace();
            return R.error("文件处理失败: " + e.getMessage());
        }
    }

    /**
     * 导入SHP文件 - 简化版本，只需要.shp文件
     */
    private R<List<InputTaskFenceDto>> importShpFile(String fileUrl, String fileName, String areaCode, String areaName) {
        File tempFile = null;
        File tempDir = null;
        try {
            // 创建临时目录
            tempDir = Files.createTempDirectory("shp_import_" + System.currentTimeMillis()).toFile();

            // 只下载.shp主文件
            tempFile = downloadShapefileComponent(fileUrl, fileName, tempDir);
            if (tempFile == null || !tempFile.exists()) {
                return R.error("无法下载SHP文件: " + fileName);
            }

            System.out.println("成功下载SHP文件: " + tempFile.getAbsolutePath() + " (" + tempFile.length() + " bytes)");

            // 解析SHP文件
            List<InputElectronicFenceFile> fenceData = parseSHPFormat(tempFile.getAbsolutePath(), fileName.replace(".shp", "").replace(".SHP", ""));

            if (fenceData.isEmpty()) {
                return R.error("SHP文件解析成功但未找到有效的围栏数据");
            }

            // 验证区域字段
            R<?> validationResult = validateAreaFields(fenceData);
            if (!validationResult.isSuccess()) {
                return R.error(validationResult.getMsg());
            }

            return processFenceData(fenceData, areaCode, areaName, FileFormat.SHP);

        } catch (Exception e) {
            e.printStackTrace();
            return R.error("SHP文件处理失败: " + e.getMessage());
        } finally {
            // 清理临时文件
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
            if (tempDir != null && tempDir.exists()) {
                deleteDirectory(tempDir);
            }
        }
    }

    /**
     * 解析SHP格式 - 只取外环版本
     */
    private List<InputElectronicFenceFile> parseSHPFormat(String shpFilePath, String baseName) {
        List<InputElectronicFenceFile> result = new ArrayList<>();
        FileDataStore store = null;
        SimpleFeatureIterator iterator = null;

        try {
            File shpFile = new File(shpFilePath);
            if (!shpFile.exists()) {
                throw new IOException("SHP文件不存在: " + shpFilePath);
            }

            System.out.println("开始解析SHP文件: " + shpFile.getAbsolutePath());

            // 读取SHP文件
            store = FileDataStoreFinder.getDataStore(shpFile);
            SimpleFeatureSource featureSource = store.getFeatureSource();
            SimpleFeatureCollection features = featureSource.getFeatures();

            int featureCount = features.size();
            System.out.println("SHP文件包含 " + featureCount + " 个要素");

            iterator = features.features();
            int counter = 1;

            while (iterator.hasNext()) {
                SimpleFeature feature = iterator.next();
                InputElectronicFenceFile item = new InputElectronicFenceFile();

                // 设置ID
                String featureId = feature.getID();
                item.setId(baseName + "_" + counter);

                // 解析几何数据 - 只取外环
                Object defaultGeometry = feature.getDefaultGeometry();
                if (defaultGeometry instanceof Geometry) {
                    Geometry geometry = (Geometry) defaultGeometry;

                    // 转换几何类型：将MULTIPOLYGON转换为POLYGON（只取外环）
                    String wkt = geometry.toString();
                    if (wkt != null) {
                        item.setGeom(wkt);

                        // 解析属性字段
                        parseShapefileAttributes(feature, item, baseName);

                        result.add(item);
                    } else {
                        System.out.println("要素 " + counter + " 几何转换失败");
                    }
                }
                counter++;
            }

            System.out.println("成功解析 " + result.size() + " 个要素（只取外环）");

        } catch (Exception e) {
            throw new RuntimeException("解析SHP文件失败: " + e.getMessage(), e);
        } finally {
            if (iterator != null) {
                iterator.close();
            }
            if (store != null) {
                store.dispose();
            }
        }

        return result;
    }

    /**
     * 合并所有POLYGON环为单环
     */
    private String mergeAllPolygonRings(String polygonWkt) {

        if (polygonWkt == null) {
            return null;
        }
        // 处理"),("、") , ("、") ,("等各种情况
        return polygonWkt.replaceAll("\\)\\s*,\\s*\\(", ",");

    }

    /**
     * 下载SHP文件组件 - 简化版本
     */
    private File downloadShapefileComponent(String fileUrl, String fileName, File tempDir) {
        try {
            URL url = new URL(fileUrl);
            File outputFile = new File(tempDir, fileName);

            // 直接下载文件
            try (InputStream in = url.openStream()) {
                Files.copy(in, outputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            return outputFile.exists() ? outputFile : null;

        } catch (Exception e) {
            System.out.println("下载文件失败: " + fileUrl + " - " + e.getMessage());
            return null;
        }
    }

    /**
     * 对URL中的中文字符进行编码
     */
    private String encodeChineseCharacters(String url) {
        try {
            // 分离URL的路径部分和查询参数部分
            int queryIndex = url.indexOf('?');
            String pathPart = queryIndex >= 0 ? url.substring(0, queryIndex) : url;
            String queryPart = queryIndex >= 0 ? url.substring(queryIndex) : "";

            // 对路径部分进行编码
            String[] pathSegments = pathPart.split("/");
            for (int i = 0; i < pathSegments.length; i++) {
                if (containsChinese(pathSegments[i])) {
                    pathSegments[i] = java.net.URLEncoder.encode(pathSegments[i], StandardCharsets.UTF_8.name()).replace("+", "%20"); // 将+替换为%20，更符合URL编码标准
                }
            }

            // 重新组合URL
            String encodedPath = String.join("/", pathSegments);
            return encodedPath + queryPart;

        } catch (Exception e) {
            // 如果编码失败，返回原URL
            return url;
        }
    }

    /**
     * 检查字符串是否包含中文字符
     */
    private boolean containsChinese(String str) {
        if (StringUtils.isBlank(str)) {
            return false;
        }
        for (char c : str.toCharArray()) {
            if (isChineseCharacter(c)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断字符是否为中文字符
     */
    private boolean isChineseCharacter(char c) {
        Character.UnicodeBlock ub = Character.UnicodeBlock.of(c);
        return ub == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS || ub == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS || ub == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A || ub == Character.UnicodeBlock.GENERAL_PUNCTUATION || ub == Character.UnicodeBlock.CJK_SYMBOLS_AND_PUNCTUATION || ub == Character.UnicodeBlock.HALFWIDTH_AND_FULLWIDTH_FORMS;
    }


    /**
     * 解析SHP文件属性字段
     */
    private void parseShapefileAttributes(SimpleFeature feature, InputElectronicFenceFile item, String baseName) {
        // 设置默认值
        item.setFenceType(1000);
        item.setHasVideo(false);
        item.setTimeOut(0);

        // 获取属性列表和属性类型
        List<Object> attributes = feature.getAttributes();
        org.opengis.feature.type.AttributeDescriptor[] descriptors = feature.getFeatureType().getAttributeDescriptors().toArray(new org.opengis.feature.type.AttributeDescriptor[0]);

        // 遍历属性字段
        for (int i = 0; i < attributes.size(); i++) {
            Object attrValue = attributes.get(i);

            // 跳过几何字段（通常是第一个）
            if (attrValue instanceof Geometry) {
                continue;
            }

            if (attrValue == null) continue;

            String stringValue = attrValue.toString().trim();
            if (StringUtils.isBlank(stringValue)) continue;

            // 获取属性名
            String attrName = "";
            if (i < descriptors.length) {
                attrName = descriptors[i].getLocalName().toLowerCase();
            } else {
                attrName = "field_" + i;
            }

            // 根据常见的SHP字段名映射
            if (attrName.contains("name") || attrName.contains("名称") || attrName.contains("nam") || attrName.contains("name_")) {
                if (StringUtils.isBlank(item.getAreaName())) {
                    item.setAreaName(stringValue);
                }
            } else if (attrName.contains("code") || attrName.contains("编码") || attrName.contains("id") || attrName.contains("code_") || attrName.contains("id_")) {
                if (StringUtils.isBlank(item.getAreaCode())) {
                    item.setAreaCode(stringValue);
                }
            } else if (attrName.contains("type") || attrName.contains("类型") || attrName.contains("typ")) {
                try {
                    item.setFenceType(Integer.parseInt(stringValue));
                } catch (NumberFormatException e) {
                    // 如果无法解析为数字，使用默认值
                }
            }
        }

        // 如果区域名称为空，使用基础名称
        if (StringUtils.isBlank(item.getAreaName())) {
            item.setAreaName(baseName);
        }

        // 如果区域编码为空，使用ID
        if (StringUtils.isBlank(item.getAreaCode())) {
            item.setAreaCode(item.getId());
        }
    }

    /**
     * 验证areaCode和areaName字段
     * 只要有一条数据的areaCode或areaName为空，就返回错误
     */
    private R<?> validateAreaFields(List<InputElectronicFenceFile> fenceData) {
        if (fenceData == null || fenceData.isEmpty()) {
            return R.error("围栏数据为空");
        }

        List<String> emptyAreaItems = new ArrayList<>();

        for (int i = 0; i < fenceData.size(); i++) {
            InputElectronicFenceFile item = fenceData.get(i);
            boolean isAreaCodeEmpty = StringUtils.isBlank(item.getAreaCode());
            boolean isAreaNameEmpty = StringUtils.isBlank(item.getAreaName());

            if (isAreaCodeEmpty || isAreaNameEmpty) {
                String itemInfo = String.format("第%d条数据(ID: %s)", i + 1, StringUtils.isNotBlank(item.getId()) ? item.getId() : "未知");
                if (isAreaCodeEmpty && isAreaNameEmpty) {
                    emptyAreaItems.add(itemInfo + " - areaCode和areaName都为空");
                } else if (isAreaCodeEmpty) {
                    emptyAreaItems.add(itemInfo + " - areaCode为空");
                } else {
                    emptyAreaItems.add(itemInfo + " - areaName为空");
                }
            }
        }

        if (!emptyAreaItems.isEmpty()) {
            String errorMessage = "以下数据的areaCode或areaName字段为空:\n" + String.join("\n", emptyAreaItems) + "\n请补充完整后重新导入";
            return R.error(errorMessage);
        }

        return R.success();
    }

    /**
     * 处理围栏数据 - 跳过重复的围栏code
     */
    private R<List<InputTaskFenceDto>> processFenceData(List<InputElectronicFenceFile> fenceData, String areaCode, String areaName, FileFormat format) {
        List<InputTaskFenceDto> resultList = new ArrayList<>();
        List<String> errorIds = new ArrayList<>();
        Set<String> processedCodes = new HashSet<>(); // 用于跟踪已处理的围栏code
        List<String> skippedDuplicates = new ArrayList<>(); // 记录跳过的重复围栏code

        if (fenceData == null || fenceData.isEmpty()) {
            return R.error("未找到有效的围栏数据");
        }

        // 第一遍检查：验证数据完整性（现在只检查geom字段）
        for (InputElectronicFenceFile item : fenceData) {
            if (StringUtils.isBlank(item.getGeom())) {
                errorIds.add(item.getId());
            }
        }

        if (!errorIds.isEmpty()) {
            String errorMessage = String.format("以下ID的geom字段为空: %s", String.join(", ", errorIds));
            return R.error(errorMessage);
        }

        // 第二遍处理：处理数据并跳过重复code
        for (InputElectronicFenceFile item : fenceData) {
            String fenceCode = item.getId();

            // 检查围栏code是否重复
            if (processedCodes.contains(fenceCode)) {
                skippedDuplicates.add(fenceCode);
                continue; // 跳过重复项
            }

            // 处理数据 - 不再需要设置默认值，因为已经验证过不为空
            int verifyStatus = 0;
            InputTaskFenceDto newItem = new InputTaskFenceDto();

            if (format == FileFormat.CONF) {
                newItem.setFenceCode(fenceCode);
                newItem.setEareName(item.getAreaName());
                newItem.setEareCode(item.getAreaCode());
            } else {
                newItem.setFenceCode(UUID.randomUUID().toString().replace("-", ""));
                newItem.setEareName(areaName);
                newItem.setEareCode(areaCode);
            }
            if (electronicFenceService.CheckFenceDataNew(item.getGeom()))
                verifyStatus = 1;
            newItem.setFenceType(FenceTypeEnum.MYSELWL.getIntCode());
            newItem.setVerifyStatus(verifyStatus);
            newItem.setFenceData(item.getGeom());
            newItem.setUseStatus(ElectronicFenceStatusEnum.NOT_USABLE.getIntCode());
            newItem.setStatus(Short.valueOf("1"));

            resultList.add(newItem);
            processedCodes.add(fenceCode);
        }

        // 构建结果消息
        String message = buildProcessResultMessage(resultList.size(), skippedDuplicates, fenceData.size());

        if (!skippedDuplicates.isEmpty()) {
            return R.success(message, resultList);
        }

        return R.success(resultList);
    }

    /**
     * 构建处理结果消息
     */
    private String buildProcessResultMessage(int successCount, List<String> skippedDuplicates, int totalCount) {
        StringBuilder message = new StringBuilder();
        message.append("成功处理 ").append(successCount).append(" 个围栏");

        if (!skippedDuplicates.isEmpty()) {
            message.append("，跳过 ").append(skippedDuplicates.size()).append(" 个重复围栏");
            if (skippedDuplicates.size() <= 5) {
                message.append(": ").append(String.join(", ", skippedDuplicates));
            } else {
                message.append(": ").append(String.join(", ", skippedDuplicates.subList(0, 5))).append("...等");
            }
        }

        return message.toString();
    }

    /**
     * 构建最终结果消息
     */
    private String buildResultMessage(int totalSuccess, List<String> skippedDuplicates, List<String> errors) {
        StringBuilder message = new StringBuilder();
        message.append("导入完成，成功导入 ").append(totalSuccess).append(" 个围栏");

        if (!skippedDuplicates.isEmpty()) {
            message.append("，跳过 ").append(skippedDuplicates.size()).append(" 个重复围栏");
        }

        if (!errors.isEmpty()) {
            message.append("，").append(errors.size()).append(" 个文件处理失败");
            message.append("。失败详情: ");
            // 限制显示的错误数量，避免消息过长
            int maxErrorsToShow = Math.min(errors.size(), 10);
            for (int i = 0; i < maxErrorsToShow; i++) {
                if (i > 0) {
                    message.append("; ");
                }
                message.append("[").append(i + 1).append("] ").append(errors.get(i));
            }
            if (errors.size() > maxErrorsToShow) {
                message.append("...等共").append(errors.size()).append("个错误");
            }
        }

        return message.toString();
    }

    /**
     * 递归删除目录
     */
    private void deleteDirectory(File directory) {
        if (directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    deleteDirectory(file);
                }
            }
        }
        directory.delete();
    }

    /**
     * 解析.conf格式（JSON数组格式）
     */
    private List<InputElectronicFenceFile> parseConfFormat(String content) throws IOException {
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return objectMapper.readValue(content, new TypeReference<List<InputElectronicFenceFile>>() {
        });
    }

    /**
     * 解析WKT格式
     */
    private List<InputElectronicFenceFile> parseWKTFormat(String content, String fileName) {
        List<InputElectronicFenceFile> result = new ArrayList<>();
        String[] lines = content.split("\n");
        int counter = 1;

        for (String line : lines) {
            line = line.trim();
            if (StringUtils.isBlank(line) || line.startsWith("--")) {
                continue; // 跳过空行和注释
            }

            InputElectronicFenceFile item = new InputElectronicFenceFile();
            // 使用文件名和计数器生成唯一ID
            String baseName = fileName.replaceAll("\\.[^.]+$", ""); // 移除扩展名
            item.setId(baseName + "_WKT_" + counter);
            item.setGeom(line);
            item.setFenceType(1000); // 默认类型
            item.setHasVideo(false);
            item.setTimeOut(0);

            result.add(item);
            counter++;
        }

        return result;
    }

    /**
     * 解析GeoJSON格式
     */
    private List<InputElectronicFenceFile> parseGeoJSONFormat(String content) throws IOException {
        List<InputElectronicFenceFile> result = new ArrayList<>();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        JsonNode rootNode = objectMapper.readTree(content);

        if (rootNode.has("type")) {
            String type = rootNode.get("type").asText();

            if ("FeatureCollection".equals(type)) {
                // 处理FeatureCollection
                JsonNode features = rootNode.get("features");
                if (features != null && features.isArray()) {
                    for (JsonNode feature : features) {
                        InputElectronicFenceFile item = parseGeoJSONFeature(feature);
                        if (item != null) {
                            result.add(item);
                        }
                    }
                }
            } else if ("Feature".equalsIgnoreCase(type)) {
                // 单个Feature
                InputElectronicFenceFile item = parseGeoJSONFeature(rootNode);
                if (item != null) {
                    result.add(item);
                }
            }
        }

        return result;
    }

    /**
     * 解析GeoJSON的单个Feature
     */
    private InputElectronicFenceFile parseGeoJSONFeature(JsonNode featureNode) {
        if (!featureNode.has("geometry")) {
            return null;
        }

        InputElectronicFenceFile item = new InputElectronicFenceFile();

        // 解析ID
        if (featureNode.has("id")) {
            item.setId(featureNode.get("id").asText());
        } else {
            // 生成基于时间戳的唯一ID
            item.setId("GEOJSON_FENCE_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8));
        }

        // 解析属性
        if (featureNode.has("properties")) {
            JsonNode properties = featureNode.get("properties");
            if (properties.has("fenceType")) {
                item.setFenceType(properties.get("fenceType").asInt());
            } else {
                item.setFenceType(1000);
            }

            if (properties.has("hasVideo")) {
                item.setHasVideo(properties.get("hasVideo").asBoolean());
            } else {
                item.setHasVideo(false);
            }

            if (properties.has("timeOut")) {
                item.setTimeOut(properties.get("timeOut").asInt());
            } else {
                item.setTimeOut(0);
            }

//            if (properties.has("taskcode")) {
//                item.set(properties.get("taskcode").asText());
//            }

            if (properties.has("platform")) {
                item.setPlatform(properties.get("platform").asText());
            }

            if (properties.has("areaName")) {
                item.setAreaName(properties.get("areaName").asText());
            }

            if (properties.has("areaCode")) {
                item.setAreaCode(properties.get("areaCode").asText());
            }
        } else {
            item.setFenceType(FenceTypeEnum.MYSELWL.getIntCode());
            item.setHasVideo(false);
            item.setTimeOut(0);
        }

        // 解析几何数据并转换为WKT
        JsonNode geometryNode = featureNode.get("geometry");
        Geometry geometry = GeometryUtils.parseWithGeoTools(geometryNode);

        String wkt = geometry.toString();

        item.setGeom(wkt);

        return item;
    }


    private String convertPointToWKT(JsonNode coordinates) {
        if (!coordinates.isArray() || coordinates.size() < 2) return null;
        double x = coordinates.get(0).asDouble();
        double y = coordinates.get(1).asDouble();
        return String.format("POINT (%f %f)", x, y);
    }

    private String convertLineStringToWKT(JsonNode coordinates) {
        if (!coordinates.isArray()) return null;
        StringBuilder sb = new StringBuilder("LINESTRING (");
        for (int i = 0; i < coordinates.size(); i++) {
            JsonNode point = coordinates.get(i);
            if (point.isArray() && point.size() >= 2) {
                if (i > 0) sb.append(", ");
                sb.append(point.get(0).asDouble()).append(" ").append(point.get(1).asDouble());
            }
        }
        sb.append(")");
        return sb.toString();
    }

    private String convertPolygonToWKT(JsonNode coordinates) {
        if (!coordinates.isArray()) return null;
        StringBuilder sb = new StringBuilder("POLYGON (");
        for (int i = 0; i < coordinates.size(); i++) {
            JsonNode ring = coordinates.get(i);
            if (ring.isArray()) {
                if (i > 0) sb.append(", ");
                sb.append("(");
                for (int j = 0; j < ring.size(); j++) {
                    JsonNode point = ring.get(j);
                    if (point.isArray() && point.size() >= 2) {
                        if (j > 0) sb.append(", ");
                        sb.append(point.get(0).asDouble()).append(" ").append(point.get(1).asDouble());
                    }
                }
                sb.append(")");
            }
        }
        sb.append(")");
        return sb.toString();
    }

    private String convertMultiPolygonToWKT(JsonNode coordinates) {
        if (!coordinates.isArray()) return null;
        StringBuilder sb = new StringBuilder("MULTIPOLYGON (");
        for (int i = 0; i < coordinates.size(); i++) {
            JsonNode polygon = coordinates.get(i);
            if (polygon.isArray()) {
                if (i > 0) sb.append(", ");
                sb.append("(");
                for (int j = 0; j < polygon.size(); j++) {
                    JsonNode ring = polygon.get(j);
                    if (ring.isArray()) {
                        if (j > 0) sb.append(", ");
                        sb.append("(");
                        for (int k = 0; k < ring.size(); k++) {
                            JsonNode point = ring.get(k);
                            if (point.isArray() && point.size() >= 2) {
                                if (k > 0) sb.append(", ");
                                sb.append(point.get(0).asDouble()).append(" ").append(point.get(1).asDouble());
                            }
                        }
                        sb.append(")");
                    }
                }
                sb.append(")");
            }
        }
        sb.append(")");
        return sb.toString();
    }

    /**
     * 从URL中提取文件名
     */
    private String getFileNameFromUrl(String url) {
        if (StringUtils.isBlank(url)) {
            return "unknown";
        }
        String[] parts = url.split("/");
        return parts[parts.length - 1];
    }

    /**
     * 检测文件格式
     */
    private FileFormat detectFileFormat(String fileName, String content) {
        if (fileName.toLowerCase().endsWith(".conf")) {
            return FileFormat.CONF;
        } else if (fileName.toLowerCase().endsWith(".wkt")) {
            return FileFormat.WKT;
        } else if (fileName.toLowerCase().endsWith(".geojson") || fileName.toLowerCase().endsWith(".json")) {
            return FileFormat.GEOJSON;
        } else if (fileName.toLowerCase().endsWith(".shp")) {
            return FileFormat.SHP;
        }

        // 通过内容检测
        if (content.trim().startsWith("[")) {
            return FileFormat.CONF;
        } else if (content.trim().startsWith("{")) {
            return FileFormat.GEOJSON;
        } else if (content.toUpperCase().contains("POLYGON") || content.toUpperCase().contains("POINT") || content.toUpperCase().contains("LINESTRING")) {
            return FileFormat.WKT;
        }

        return FileFormat.UNKNOWN;
    }

    /**
     * 文件格式枚举
     */
    private enum FileFormat {
        CONF, WKT, GEOJSON, SHP, UNKNOWN
    }


}