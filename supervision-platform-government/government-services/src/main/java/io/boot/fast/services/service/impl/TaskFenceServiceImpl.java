package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.boot.fast.api.government.model.req.AddTaskFenceReq;
import io.boot.fast.common.config.ProjectConfig;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.geo.CRS;
import io.boot.fast.common.domain.geo.Feature;
import io.boot.fast.common.domain.geo.FeatureCollection;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.EnhancedShapefileExporterUtil;
import io.boot.fast.common.utils.geoJson.GeoJSONExporterUtil;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.file.FileUtils;
import io.boot.fast.dao.domain.dto.FencePointDto;
import io.boot.fast.dao.domain.entity.TaskFence;
import io.boot.fast.dao.mapper.TaskFenceMapper;
import io.boot.fast.file.controller.FileController;
import io.boot.fast.file.domain.FileVo;
import io.boot.fast.file.utils.FileServiceHolder;
import io.boot.fast.services.service.ITaskFenceService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.feature.DefaultFeatureCollection;
import org.geotools.feature.simple.SimpleFeatureBuilder;
import org.geotools.feature.simple.SimpleFeatureTypeBuilder;
import org.geotools.referencing.crs.DefaultGeographicCRS;
import org.locationtech.jts.geom.*;
import org.opengis.feature.simple.SimpleFeature;
import org.opengis.feature.simple.SimpleFeatureType;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.commons.CommonsMultipartFile;

import java.io.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TaskFenceServiceImpl extends ServiceImpl<TaskFenceMapper, TaskFence> implements ITaskFenceService {

    @Autowired
    private TaskFenceMapper taskFenceMapper;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private Environment environment;
    @Autowired
    private FileController fileController;

    @Override
    public List<TaskFence> selectList(TaskFence taskFence) {
        return taskFenceMapper.selectList(getQW(taskFence));
    }

    @Override
    public TaskFence detailsById(Long id) {
        return taskFenceMapper.selectById(id);
    }

    @Override
    public List<TaskFence> selectByTaskCode(String taskCode,Long complayid)
    {
        List<TaskFence> reslist = taskFenceMapper.selectList(Wrappers.lambdaQuery(TaskFence.class)
                .eq(taskCode != null, TaskFence::getTaskCode, taskCode)
                .eq(complayid != null, TaskFence::getCompanyId, complayid));
        return reslist;
    }

    @Override
    public R<Void> deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        int i = taskFenceMapper.deleteBatchIds(Arrays.asList(ids));
        if (i > 0) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    @Override
    public void deleteByTaskId(Long taskId) {
        if (taskId == null) {
            throw new BusinessException("任务编码不能为空");
        }
        taskFenceMapper.delete(Wrappers.lambdaQuery(TaskFence.class)
                .eq(TaskFence::getTaskId, taskId));
    }

    @Override
    public R<Void> insert(TaskFence taskFence) {
        //判断该绑定关系是否已经存在
        int count = SqlHelper.retCount(taskFenceMapper.selectCount(Wrappers.lambdaQuery(TaskFence.class)
                .eq(TaskFence::getTaskId, taskFence.getTaskId())
                .eq(TaskFence::getFenceId, taskFence.getFenceId())));
        if (count > 0) {
            return R.error("该围栏与当前任务已经绑定过了");
        }
        int insert = taskFenceMapper.insert(taskFence);
        if (insert > 0) {
            return R.success();
        } else {
            return R.error("新增失败");
        }
    }

    @Override
    public R<Void> update(TaskFence taskFence) {
        int count = SqlHelper.retCount(taskFenceMapper.selectCount(Wrappers.lambdaQuery(TaskFence.class)
                .eq(TaskFence::getTaskId, taskFence.getTaskId())
                .eq(TaskFence::getFenceId, taskFence.getFenceId())
                .ne(TaskFence::getId, taskFence.getId())));
        if (count > 0) {
            return R.error("该围栏与当前任务已经绑定过了");
        }
        int i = taskFenceMapper.updateById(taskFence);
        if (i > 0) {
            return R.success();
        } else {
            return R.error("更新失败");
        }
    }

    @Override
    public R<FileVo> export(TaskFence taskFence,String typeName, String outputPath) {
        FileVo fileVo = new FileVo();
        try {
            // 查询围栏数据
            List<TaskFence> fenceList = taskFenceMapper.selectList(Wrappers.lambdaQuery(TaskFence.class)
                    .eq(TaskFence::getTaskId, taskFence.getTaskId())
                    .eq(StringUtils.isNotBlank(taskFence.getFenceCode()), TaskFence::getFenceCode, taskFence.getFenceCode()));
            if (CollectionUtils.isEmpty(fenceList)) {
                return R.error("围栏数据不存在");
            }

            switch (taskFence.getFileType()) {
                case "shp": {
                    String fileUrl = exportTaskFenceShp(fenceList);
                    fileVo.setName(FileUtils.getName(fileUrl));
                    fileVo.setUrl(fileUrl);
                    return R.success(fileVo);
                }
                case "geojson": {
                    String fileUrl = exportTaskFenceGeoJson(fenceList);
                    fileVo.setName(FileUtils.getName(fileUrl));
                    fileVo.setUrl(fileUrl);
                    return R.success(fileVo);
                }
                case "conf":
                    String url = exportTaskFenceConf(fenceList);
                    fileVo.setName(FileUtils.getName(url));
                    fileVo.setUrl(url);
                    return R.success(fileVo);
                default:
                    return R.error("暂时不支持其他格式");
            }

        } catch (Exception e) {
            e.printStackTrace();
            return R.error("导出失败");
        }
    }

    /**
     * 导出Shp格式围栏
     * @param fenceList
     * @return
     * @throws Exception
     */
    public String exportTaskFenceShp(List<TaskFence> fenceList) {
        try {
            String projectDir = System.getProperty("user.dir");
            // 1. 创建基础路径
            Path baseDir = Paths.get(Objects.requireNonNull(projectDir));

            // 2. 创建自动命名的子目录 (按项目/数据类型/日期)
            Path outputDir = EnhancedShapefileExporterUtil.createAutoNamedDirectory(
                    baseDir,
                    "Map",
                    "shp",
                    new SimpleDateFormat("yyyyMMdd").format(new Date())
            );

            // 3. 创建示例多边形数据
            SimpleFeatureCollection polygonData = loadFeaturesFromDatabase(fenceList);

            // 4. 导出数据
            File shpFile = null;
            if (polygonData != null) {
                shpFile = new File(Objects.requireNonNull(EnhancedShapefileExporterUtil.exportData(polygonData, outputDir, "polygon_data")));
            }
            // 4. 打包SHP相关文件到ZIP
            String filename = EnhancedShapefileExporterUtil.generateUniqueFilename("polygon_data", ".zip");
            File outputFile = EnhancedShapefileExporterUtil.ensureUniqueFile(outputDir, filename);
            String zipPath = EnhancedShapefileExporterUtil.packShapefiles(shpFile, outputFile);
            log.info("SHP文件已打包至: {}", zipPath);
            File file = new File(zipPath);
            //  文件上传到文件服务地址
            DiskFileItemFactory factory = new DiskFileItemFactory(16, null);
            FileItem item = factory.createItem("file", "text/plain", true, file.getName());

            try (FileInputStream fis = new FileInputStream(file)) {
                IOUtils.copy(fis, item.getOutputStream());
            }
            MultipartFile multipartFile = new CommonsMultipartFile(item);
            String url = FileServiceHolder.getDefault().uploadFile(multipartFile);
            // 清理临时文件
            EnhancedShapefileExporterUtil.cleanTempFiles(outputDir);
            return url;
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    /**
     * 导出GeoJson格式围栏
     * @param fenceList
     * @return
     * @throws Exception
     */
    public String exportTaskFenceGeoJson(List<TaskFence> fenceList) {
        // 将 GeoJSON 内容写入文件
        try {
            String projectDir = ProjectConfig.getProfile();
            // 1. 创建基础路径
            Path baseDir = Paths.get(Objects.requireNonNull(projectDir));
            Path outputDir = EnhancedShapefileExporterUtil.createAutoNamedDirectory(
                    baseDir,
                    "Map",
                    "geojson",
                    new SimpleDateFormat("yyyyMMdd").format(new Date())
            );
            String fileName = EnhancedShapefileExporterUtil.generateUniqueFilename("geoJson_data", ".geojson");

            File directory = new File(outputDir.toUri()); // 或使用 / 在Unix系统
            if (!directory.exists()) {
                directory.mkdirs(); // 创建所有必需的父目录
            }
            File outputFile = new File(directory,fileName);
            FileWriter writer = new FileWriter(outputFile);
            List<List<double[]>> coordinates = new ArrayList<>();

            // 创建geoJson格式数据
            FeatureCollection featureCollection = new FeatureCollection();
            List<Feature> featureList = new ArrayList<>();
            featureCollection.setName("genJson数据");
            featureCollection.setType("FeatureCollection");
            featureCollection.setCrs(new CRS("name",new HashMap<>()));
            for (TaskFence fence : fenceList) {
                Long id = fence.getId();
                String name = fence.getFenceCode();

                if (StringUtils.isBlank(fence.getFenceData())) {
                    log.warn("空的围栏数据：ID = {}", id);
                    continue;
                }
                // 解析-JSON数据-
                ObjectMapper mapper = new ObjectMapper();
                mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                List<List<FencePointDto>> fencePoints =  mapper.readValue(fence.getFenceData(), new TypeReference<List<List<FencePointDto>>>() {
                });

                if (fencePoints.isEmpty()) {
                    log.warn("解析失败或无有效点：ID = {}", id);
                    continue;
                }
                // 组装数据
                // 遍历并过滤有效坐标点
                for (List<FencePointDto> fencePointDtoList :fencePoints) {
                    List<double[]> coordinatelist = new ArrayList<>();
                    for (FencePointDto point : fencePointDtoList) {
                        if (isValidPoint(point)) {
                            coordinatelist.add(new double[]{point.getLng(), point.getLat()});
                        }
                    }
                    // 添加第一个点闭合多边形
                    //coordinatelist.add(new double[]{fencePointDtoList.get(0).getLng(), fencePointDtoList.get(0).getLat()});
                    coordinates.add(coordinatelist);
                }

                Feature feature = GeoJSONExporterUtil.createFeatures(coordinates, name);
                featureList.add(feature);
            }
            featureCollection.setFeatures(featureList);
            writer.write(JSON.toJSONString(featureCollection));
            writer.close();
            //  文件上传到文件服务地址
            DiskFileItemFactory factory = new DiskFileItemFactory(16, null);
            FileItem item = factory.createItem("file", "text/plain", true, outputFile.getName());

            try (FileInputStream fis = new FileInputStream(outputFile)) {
                IOUtils.copy(fis, item.getOutputStream());
            }
            MultipartFile multipartFile = new CommonsMultipartFile(item);
            return FileServiceHolder.getDefault().uploadFile(multipartFile);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return null;
    }

    /**
     * 导出conf格式围栏
     * @param fenceList
     * @return
     * @throws Exception
     */
    public String exportTaskFenceConf(List<TaskFence> fenceList) throws Exception {

            //生成当前所有已经生效的任务围栏
            if(null == fenceList || fenceList.isEmpty()) return null;
            //生成车端下发的任务围栏配置
            JSONArray jsonArray = new JSONArray();
            for(TaskFence item : fenceList)
            {
                // 将JSONObject添加到JSONArray中
                // 解析-JSON数据-
                ObjectMapper mapper = new ObjectMapper();
                mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                List<List<FencePointDto>> fencePoints =  mapper.readValue(item.getFenceData(), new TypeReference<List<List<FencePointDto>>>() {
                });
                String geom = "";
                if(!(null == fencePoints || fencePoints.isEmpty())) geom = GetFenceDataToJson(fencePoints);
                if(geom.isEmpty()) continue;
                try
                {
                    JSONObject person = new JSONObject();
                    String fencetype = "1000";
                    if(null != item.getFenceType()) {
                        fencetype = item.getFenceType().toString();
                    }
                    person.put("fenceType", fencetype);
                    person.put("hasVideo", false);
                    String taskCode = "";
                    if(!(null == item.getTaskCode() || item.getTaskCode().isEmpty())) taskCode = item.getTaskCode();
                    person.put("taskcode", taskCode);
                    person.put("platform", "C2M");
                    person.put("timeOut", 0);
                    person.put("geom", geom);
                    jsonArray.add(person);
                }catch(JSONException e)
                {
                    continue;
                }
            }
            String jsontext = jsonArray.toJSONString();
            if(jsontext.isEmpty()) return null;
            //保存车端全量围栏配置到文件
            return SaveTaskFenceToFile(jsontext);
    }

    private String GetFenceDataToJson(List<List<FencePointDto>> list)
    {
        StringBuilder strText = new StringBuilder();
        do
        {
            if(null == list || list.isEmpty()) break;

            strText = new StringBuilder("MULTIPOLYGON((");
            for(List<FencePointDto> pointDtos : list){
                int count = pointDtos.size(), index = 0;
                strText.append("(");
                for(FencePointDto point : pointDtos)
                {
                    strText.append(point.getLng().toString()).append(" ").append(point.getLat().toString());
                    if(!(count - 1 == index)) strText.append(",");
                    index++;
                }
                strText.append(")");
                // 判断是否是最后一条
                if(list.indexOf(pointDtos) != list.size() - 1) {
                    strText.append(",");
                }
            }
            strText.append("))");
        }while(false);
        return strText.toString();
    }

    private String SaveTaskFenceToFile(String strText) throws Exception {

        String fileUrl = "";
        if(strText.isEmpty()) return fileUrl;
        String projectDir = ProjectConfig.getProfile();
        // 1. 创建基础路径
        Path baseDir = Paths.get(Objects.requireNonNull(projectDir));
        // 2. 创建自动命名的子目录 (按项目/数据类型/日期)
        String dateStr = new SimpleDateFormat("yyyyMMdd").format(new Date());
        Path outputDir = EnhancedShapefileExporterUtil.createAutoNamedDirectory(
                baseDir,
                "TaskFence",
                dateStr
        );
        File directory = new File(outputDir.toUri()); // 或使用 / 在Unix系统
        if (!directory.exists()) {
            directory.mkdirs(); // 创建所有必需的父目录
        }
        String finelName = "taskFences.conf";
        File file = new File(directory,finelName);
        // 使用try-with-resources语句自动关闭资源
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            // 写入文本到文件
            writer.write(strText);
        }catch(IOException e)
        {
            return fileUrl;
        }
        //  文件上传到文件服务地址
        DiskFileItemFactory factory = new DiskFileItemFactory(16, null);
        FileItem item = factory.createItem("file", "text/plain", true, file.getName());

        try (FileInputStream fis = new FileInputStream(file)) {
            IOUtils.copy(fis, item.getOutputStream());
        }
        MultipartFile multipartFile = new CommonsMultipartFile(item);
        fileUrl = FileServiceHolder.getDefault().uploadFile(multipartFile);
        return fileUrl;
    }

    /**
     * 从数据库加载坐标数据，并指定目标坐标系
     */
    private static SimpleFeatureCollection loadFeaturesFromDatabase(List<TaskFence> fenceList) {
        // 创建要素类型，指定目标坐标系
        try {
            // 配置-SimpleFeatureType-
            SimpleFeatureTypeBuilder typeBuilder = new SimpleFeatureTypeBuilder();
            typeBuilder.setName("PolygonData");
            typeBuilder.setCRS(DefaultGeographicCRS.WGS84);
            typeBuilder.add("the_geom", MultiPolygon.class); // 使用MultiPolygon类型
            typeBuilder.add("name", String.class);
            typeBuilder.add("gb", Long.class); // 添加"gb"字段
            typeBuilder.add("geometry", MultiPolygon.class); // 添加"geometry"字段

            SimpleFeatureType featureType = typeBuilder.buildFeatureType();
            SimpleFeatureBuilder featureBuilder = new SimpleFeatureBuilder(featureType);
            GeometryFactory geometryFactory = new GeometryFactory();

            DefaultFeatureCollection collection = new DefaultFeatureCollection(null, featureType);

            // 遍历-围栏数据-
            for (TaskFence taskFence : fenceList) {
                Long id = taskFence.getId();
                String name = taskFence.getFenceCode();

                if (StringUtils.isBlank(taskFence.getFenceData())) {
                    log.warn("空的围栏数据：ID = {}", id);
                    continue;
                }

                // 解析-JSON数据-
                ObjectMapper mapper = new ObjectMapper();
                mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                List<List<FencePointDto>> fencePoints =  mapper.readValue(taskFence.getFenceData(), new TypeReference<List<List<FencePointDto>>>() {
                });

                if (fencePoints == null || fencePoints.isEmpty()) {
                    log.warn("解析失败或无有效点：ID = {}", id);
                    continue;
                }

                Polygon[] polygonList = new Polygon[fencePoints.size()];
                int index = 0;
                for (List<FencePointDto> pointDtos : fencePoints) {
                    Polygon polygon = createPolygon(pointDtos, geometryFactory);
                    if (polygon != null) {
                        polygonList[index++] = polygon;
                    }
                }
                log.info("Hafsa {}", (Object) polygonList);
                // 调整数组大小（移除 null 值）或直接使用 index
                if (index == 0) {
                    log.error("无法从点构建任何多边形：ID = {}", id);
                    continue;
                }
                MultiPolygon multiPolygon = geometryFactory.createMultiPolygon(Arrays.copyOf(polygonList, index));

                // 构建 Feature
                // 注意：featureBuilder.add() 的顺序必须与 Schema 定义的顺序一致
                featureBuilder.add(multiPolygon); // the_geom
                featureBuilder.add(name);        // name
                featureBuilder.add(id);          // gb (ID)
                featureBuilder.add(multiPolygon); // geometry

                SimpleFeature feature = featureBuilder.buildFeature(name); // 使用 name 作为 Feature ID
                collection.add(feature);
            }


            return collection;

        } catch (Exception e) {
            log.error("组装数据失败: {}", e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private static Polygon createPolygon(List<FencePointDto> points, GeometryFactory factory) {
        // 前置校验：检查输入参数有效性
        if (points == null || points.isEmpty()) {
            log.warn("坐标点列表为空或为null");
            return null;
        }

        if (factory == null) {
            log.warn("GeometryFactory为null");
            return null;
        }

        List<Coordinate> coordinates = new ArrayList<>();
        int validPointCount = 0;

        // 遍历并过滤有效坐标点

        for (FencePointDto point : points) {
            if (isValidPoint(point)) {
                coordinates.add(new Coordinate(point.getLng(), point.getLat()));
                validPointCount++;
            }
        }

        // 验证多边形有效性：至少需要3个不共线点
        if (validPointCount < 3) {
            log.warn("有效坐标点数量不足，无法构建多边形。需要至少3个点，当前：{}", validPointCount);
            return null;
        }

        // 检查多边形是否闭合，若未闭合则添加首点坐标
        Coordinate firstCoord = coordinates.get(0);
        Coordinate lastCoord = coordinates.get(coordinates.size() - 1);
        if (!firstCoord.equals2D(lastCoord)) {
            coordinates.add(new Coordinate(firstCoord.x, firstCoord.y));
        }

        try {
            // 创建线性环并构建多边形
            LinearRing linearRing = factory.createLinearRing(
                    coordinates.toArray(new Coordinate[0])
            );
            return factory.createPolygon(linearRing);

        } catch (IllegalArgumentException e) {
            log.error("构建多边形时出现几何错误：{}", e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("构建多边形时出现未知错误：{}", e.getMessage());
            return null;
        }
    }

    /**
     * 验证坐标点是否有效
     */
    private static boolean isValidPoint(FencePointDto point) {
        if (point == null) {
            return false;
        }

        // 检查经纬度是否为null且在合理范围内
        if (point.getLng() == null || point.getLat() == null) {
            return false;
        }

        // 简单范围验证（可根据实际需求调整）
        double lng = point.getLng();
        double lat = point.getLat();
        return (lng >= -180 && lng <= 180) && (lat >= -90 && lat <= 90);
    }

    @Override
    public List<TaskFence> selectByTaskId(Long taskId,Long complayid) {
        List<TaskFence> list = taskFenceMapper.selectList(Wrappers.lambdaQuery(TaskFence.class)
                .eq(taskId !=null, TaskFence::getTaskId, taskId)
                .eq(null != complayid, TaskFence::getCompanyId, complayid)
                .orderByAsc(TaskFence::getId));
        return list;
    }

    @Override
    public void insertAndUpdate(Long taskId, String taskCode, List<AddTaskFenceReq> taskFenceList) {
        log.debug("批量保存和更新任务围栏数据,taskId:{},taskFenceList:{}", taskId, JSON.toJSONString(taskFenceList));
        if (CollectionUtils.isEmpty(taskFenceList)) {
            taskFenceList = new ArrayList<>();
        }
        List<TaskFence> addList = taskFenceList.stream().map(addTaskFenceReq -> {
            TaskFence addTaskFence = new TaskFence();
            BeanUtils.copyProperties(addTaskFenceReq, addTaskFence);
            addTaskFence.setTaskId(taskId);
            addTaskFence.setTaskCode(taskCode);
            addTaskFence.setVerifyStatus(addTaskFenceReq.getVerifyStatus());
            addTaskFence.setCreateTime(LocalDateTime.now());
            return addTaskFence;
        }).collect(Collectors.toList());
        //开始将三部分数据入库
        transactionTemplate.executeWithoutResult(status -> {
            taskFenceMapper.delete(Wrappers.lambdaQuery(TaskFence.class)
                    .eq(TaskFence::getTaskCode, taskCode));
            if (CollectionUtils.isNotEmpty(addList)) {
                this.saveBatch(addList);
            }
        });
    }


    /**
     * 构建查询参数
     *
     * @param
     * @return
     */
    private LambdaQueryWrapper<TaskFence> getQW(TaskFence taskFence) {
        if (taskFence == null) {
            taskFence = new TaskFence();
        }
        LambdaQueryWrapper<TaskFence> lambdaQueryWrapper = Wrappers.lambdaQuery(TaskFence.class)
                .eq(taskFence.getCompanyId() != null, TaskFence::getCompanyId, taskFence.getCompanyId())
                .eq(taskFence.getFenceCode() != null, TaskFence::getFenceCode, taskFence.getFenceCode())
                .eq(taskFence.getFenceType() != null, TaskFence::getFenceType, taskFence.getFenceType())
                .eq(taskFence.getId() != null, TaskFence::getId, taskFence.getId())
                .eq(taskFence.getTaskId() != null, TaskFence::getTaskId, taskFence.getTaskId())
                .orderByDesc(TaskFence::getId);
        return lambdaQueryWrapper;
    }
}
