package io.boot.fast.services.facade;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.government.model.TaskErrorBaseReportBody;
import io.boot.fast.api.government.model.TaskRunCarInfoReportBody;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.domain.geo.ConvexHull;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.EnhancedShapefileExporterUtil;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.domain.vo.TaskFencePz;
import io.boot.fast.dao.mapper.ElectronicFenceFileMapper;
import io.boot.fast.dao.mapper.TaskErrorBaseMapper;
import io.boot.fast.services.domain.model.EndpointRecordBody;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.client.TaskErrorBaseClient;
import io.boot.fast.services.feign.client.TaskRunCarInfoClient;
import io.boot.fast.services.helper.GeoHelper;
import io.boot.fast.services.rabbitMq.TaskReportMessageProducer;
import io.boot.fast.services.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author qq
 */
@Service
@Slf4j
public class EndpointFacade {

    @Resource
    private ITaskInfoService taskInfoService;

    @Resource
    private ITaskSonService taskSonService;

    @Resource
    private ITaskRunCarInfoService taskRunCarInfoService;

    @Resource
    private ITaskErrorBaseService taskErrorBaseService;

    @Resource
    private TaskRunCarInfoClient taskRunCarInfoClient;

    @Resource
    private TaskErrorBaseClient taskErrorBaseClient;

    @Resource
    private ICarInfoService iCarInfoService;

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    IElectronicFenceService electronicFenceService;

    @Resource
    ICarTaskFenceInfoService iCarTaskFenceInfoService;

    @Resource
    ICarHgSdkConfigService iCarHgSdkConfigService;

    @Autowired
    private ElectronicFenceFileMapper fenceFileMapper;

    @Autowired
    private TaskErrorBaseMapper taskErrorBaseMapper;

    @Autowired
    private Environment environment;

    @Resource
    private TaskReportMessageProducer taskReportMessageProducer;

    private boolean checkRunCarLogData(EndpointRecordBody body) {
        boolean result = true;
        do {
            if (null == body.getCarVim()) {
                break;
            }
            if (null == body.getTaskCode()) {
                break;
            }
            if (null == body.getFenceCode()) {
                break;
            }
            if (null == body.getDataMileage()) {
                break;
            }
            if (null == body.getTaskCoordinate()) {
                break;
            } else {
                String strPoint = body.getTaskCoordinate();
                String[] strTexts = strPoint.split(",");
                if (strTexts.length < 2) break;
                if (Double.valueOf(strTexts[0]) + Double.valueOf(strTexts[1]) < 0.000000001) break;
            }
            if (null == body.getTaskDataFileType()) {
                break;
            }
            if (null == body.getTaskDataSize()) {
                break;
            }
            if (null == body.getTaskDataType()) {
                break;
            }
            if (null == body.getTaskDataFile()) {
                break;
            }
            result = false;
        } while (false);
        if (result) {
            body.setTaskErrorCode("C10");
            body.setTaskErrorText("日志不完整");
        }
        return result;
    }

    //判断车端设备是否被篡改
    private boolean CheckCarParm(EndpointRecordBody body, CarInfo car) {
        boolean bChange = false;
        do {
            if (!body.getCarType().equals(car.getCarType())) {
                bChange = true;
                break;
            }
        } while (false);
        return bChange;
    }

    //
    private void datavalidation(EndpointRecordBody body, LoginUser loginUser) {
        //boolean bFBYXCJ = false;  //非必要性采集
        //boolean bCJZTYC = false;  //采集状态异常
        boolean bCarBack = false;   //车辆未授权
        boolean bNoTask = false;    //无任务采集
        boolean bStopTask = false;  //任务暂停采集
        boolean bClearTask = false;  //任务停止后采集
        boolean bFenceStatus = false; //围栏状态异常
        boolean bfenceStop = false;   //围栏已经失效
        boolean bCarChange = false;  //Car设备参数篡改
        checkRunCarLogData(body);
        boolean strictMode = true;

        // 修改点：使用 getById 显式获取，而不是依赖上下文
        // 假设 ICompanyInfoService 继承了 IService，有 getById 方法
        CompanyInfo companyInfo = null;
        if (loginUser != null && loginUser.getCompanyId() != null) {
            companyInfo = companyInfoService.getById(loginUser.getCompanyId());
        }
        // 如果获取失败，尝试 fallback (兼容旧代码逻辑，但异步下可能为null)
        if (companyInfo == null) {
            try {
                companyInfo = companyInfoService.getCompanyInfo();
            } catch (Exception e) {
                log.warn("异步线程获取CompanyInfo失败，将跳过部分严格检查");
            }
        }

        if (companyInfo != null && strictMode && CompanySwitch.OPEN.getIntCode() != companyInfo.getCompanySwitch()) {
            bCarBack = true;
        }

        String vin = body.getCarVim();
        CarInfo carInfo = iCarInfoService.selectCarInfoByVin(vin);
        if (Objects.isNull(carInfo)) {
            bCarBack = true;
        } else {
            //车辆黑名单
            if (strictMode && YesOrNoStatus.YES.getCode() != carInfo.getCollectStatus()) {
                bCarBack = true;
            }
        }
        LocalDateTime now = LocalDateTime.now();
        //判断车端设备是否被篡改
        if (carInfo != null) { // 增加判空保护
            bCarChange = CheckCarParm(body, carInfo);
        }

        // ... (后续逻辑保持不变) ...
        ElectronicFence electronicFence = electronicFenceService.selectByFenceCode(body.getFenceCode());
        if (Objects.isNull(electronicFence)) {
            bFenceStatus = true;
        } else {
            if (strictMode && YesOrNoStatus.YES.getCode() != electronicFence.getUsableFlag()) {
                bFenceStatus = true;
            } else {
                LocalDateTime fenceendTime = electronicFence.getFenceEndTime();
                //判断围栏的生效时间 C19 非围栏有效期内采集
                if (Objects.nonNull(fenceendTime)) {
                    if (fenceendTime.isAfter(now)) bfenceStop = true;
                }
            }
        }
        //使用车端上传任务子类id --start
        TaskInfo taskInfo = taskInfoService.GetByTaskCode(body.getTaskCode());
        if (Objects.isNull(taskInfo)) {
            bNoTask = true;
        } else {
            if (!TaskStatusEnum.PERFORMED.getStatus().equals(taskInfo.getStatus())) {
                bStopTask = true;
            }
            LocalDateTime taskStartTime = taskInfo.getTaskStartTime();
            if (Objects.isNull(taskStartTime)) {

            } else {
                Integer taskCycle = taskInfo.getTaskCycle();
                if (Objects.isNull(taskCycle) || taskStartTime.plusDays(taskCycle).isBefore(now)) {
                    bClearTask = true;
                }
                if (taskStartTime.isAfter(now)) {
                    bClearTask = true;
                }
            }
        }

        // ... (错误码组装逻辑保持不变) ...
        String strErrorCode = "";
        String strErrorText = "";
        if (null != body.getTaskErrorCode() && !body.getTaskErrorCode().isEmpty())
            strErrorCode = body.getTaskErrorCode();
        if (null != body.getTaskErrorText() && !body.getTaskErrorText().isEmpty())
            strErrorText = body.getTaskErrorText();
        if (bFenceStatus) {
            strErrorCode = appendText(strErrorCode, "C11");
            strErrorText = appendText(strErrorText, "围栏状态异常");
        }
        if (bCarChange) {
            strErrorCode = appendText(strErrorCode, "C4");
            strErrorText = appendText(strErrorText, "设备参数篡改");
        }
        if (bNoTask) {
            strErrorCode = appendText(strErrorCode, "C14");
            strErrorText = appendText(strErrorText, "无任务采集");
        }
        if (bStopTask) {
            strErrorCode = appendText(strErrorCode, "C16");
            strErrorText = appendText(strErrorText, "任务暂停后采集");
        }
        if (bClearTask) {
            strErrorCode = appendText(strErrorCode, "C17");
            strErrorText = appendText(strErrorText, "任务停止后采集");
        }
        if (bCarBack) {
            strErrorCode = appendText(strErrorCode, "C18");
            strErrorText = appendText(strErrorText, "车辆未授权采集");
        }
        if (bfenceStop) {
            strErrorCode = appendText(strErrorCode, "C19");
            strErrorText = appendText(strErrorText, "非围栏有效期内采集");
        }
        if (!strErrorCode.isEmpty()) {
            body.setTaskErrorText(strErrorText);
            body.setDataValidation(strErrorText);
            body.setTaskErrorCode(strErrorCode);
        }
    }

    //获取车辆的采集围栏数据
    public CarTaskFenceInfo GetTaskFenceData(String carvin) {
        CarTaskFenceInfo carfile = iCarTaskFenceInfoService.detailsByCarVin(carvin);
        return carfile;
    }

    //获取车辆的配置数据
    public CarHgSdkConfig getHgSdkConfig(String carvin) {
        CarHgSdkConfig carfile = iCarHgSdkConfigService.detailsByCarVin(carvin);
        return carfile;
    }

    //获取轨迹文件的polygon
    private Polygon GetGuijiPolyGon(String file) {
        Polygon guipoly = new Polygon();
        do {
            String taskDataFile = GeoHelper.GetFixHost(file); //这里需要将host中转
            List<CaPoint> points = GeoHelper.parseTrace(taskDataFile);
            if (null == points || points.isEmpty()) break;
            points.add(points.get(0));
            guipoly = ConvexHull.CreatePolygon(points);
        } while (false);
        return guipoly;
    }

    //获取轨迹文件的点集合
    private List<CaPoint> GetGuijiPoints(String file) {
        String taskDataFile = GeoHelper.GetFixHost(file); //这里需要将host中转
        List<CaPoint> points = GeoHelper.parseTrace(taskDataFile);
        if (null == points || points.isEmpty()) return null;
        return points;
    }

    //地信判断
    private void dxPointiDatalidation(EndpointRecordBody body) {

    }

    //根据数据类型判断是否加密
    private void checkDataIsPassword(EndpointRecordBody body) {
        if (body.getTaskDataType().equals("300")) {
            //判断是否加偏
        } else if (body.getTaskDataType().equals("301")) {
            //判断是否加密
        }
    }

    //检查轨迹点是否在围栏中(轨迹落地有一半没有在围栏里面就是非法采集)
    private void guijiDatalidation(EndpointRecordBody body) {
        do {
            if (null == body.getFenceCode()) break;
            String strFence = body.getFenceCode();
            if (!body.getTaskDataType().equals("300")) {
                break; //轨迹文件使用效验
            }
            ElectronicFence fence = electronicFenceService.selectByFenceCode(strFence);
            if (null == fence) break;
            List<ElectronicFenceFile> list = fenceFileMapper.selectList(Wrappers.lambdaQuery(ElectronicFenceFile.class)
                    .in(ElectronicFenceFile::getFenceCode, strFence));
            if (null == list) break;
            boolean bInFence = true; //默认为在围栏内
            List<CaPoint> filePoints = GetGuijiPoints(body.getTaskDataFile());
            if (Objects.isNull(filePoints)) break;
            if (filePoints.isEmpty()) break;
            //这里一个围栏出现2个文件，就是出现了
            if (list.size() > 1) {
                //add hb 围栏出现了环套环的情况
                List<org.locationtech.jts.geom.Polygon> mulitPolygon1 = new ArrayList<>();
                for (ElectronicFenceFile item : list) {
                    List<List<CaPoint>> geolists1 = GeoHelper.parseFenceData(item.getFenceAreaPoint(), "");
                    if (geolists1.isEmpty()) continue;
                    List<CaPoint> fristPoints = geolists1.get(0);
                    if (null == fristPoints || fristPoints.isEmpty()) continue;
                    fristPoints.add(fristPoints.get(0));
                    org.locationtech.jts.geom.Polygon polygon1 = ConvexHull.CreatePolygonEx(fristPoints);
                    if (null == polygon1) continue;
                    mulitPolygon1.add(polygon1);
                }
                if (mulitPolygon1.size() > 1) {
                    org.locationtech.jts.geom.Geometry difpoly = mulitPolygon1.get(0).difference(mulitPolygon1.get(1));
                    if (null != difpoly) {
                        if (!ConvexHull.pointInPolygoGeo(filePoints.get(0), difpoly)) {
                            bInFence = false;
                        }
                    }
                }
            } else {
                for (ElectronicFenceFile item : list) {
                    List<List<CaPoint>> geolists1 = GeoHelper.parseFenceData(item.getFenceAreaPoint(), "");
                    if (geolists1.isEmpty()) continue;
                    List<CaPoint> fristPoints = geolists1.get(0);
                    if (null == fristPoints || fristPoints.isEmpty()) continue;
                    fristPoints.add(fristPoints.get(0));
                    Polygon polygon1 = ConvexHull.CreatePolygon(fristPoints);
                    if (null == polygon1) continue;
                    //若第一个点在围栏外则直接越界
                    if (!ConvexHull.pointInPolygon(filePoints.get(0), polygon1)) {
                        bInFence = false;
                    }
                }
            }
            if (!bInFence) {
                String tempErrorCode = body.getTaskErrorCode();
                String tempErrorText = body.getTaskErrorText();
                if (!StringUtils.hasText(tempErrorCode)) tempErrorCode = "C2";//"非法采集";
                else tempErrorCode += ",C2";
                if (!StringUtils.hasText(tempErrorText)) tempErrorText = "地理围栏越界";
                else tempErrorText += ",地理围栏越界";
                body.setTaskErrorText(tempErrorText);
                body.setDataValidation(tempErrorText);
                body.setTaskErrorCode(tempErrorCode);
            }
        } while (false);
    }

    /**
     * 接收车端上报日志
     */
    @Transactional(rollbackFor = Exception.class)
    public void record(LoginUser loginUser, EndpointRecordBody body) {
        // 添加开始日志
        log.info("开始处理车端上报日志，CarVIN: {}, TaskCode: {}, LoginUser: {}",
                body.getCarVim(), body.getTaskCode(), loginUser);

        //检查采集的数据是否异常
        datavalidation(body, loginUser);
        log.info("数据校验完成，错误码: {}, 错误信息: {}", body.getTaskErrorCode(), body.getTaskErrorText());

        //地信判断是否合规
        dxPointiDatalidation(body);
        log.info("地信判断完成");

        //使用车端上传任务编码
        TaskInfo taskInfo = taskInfoService.GetByTaskCode(body.getTaskCode());
        log.info("查询任务信息结果: {}", taskInfo == null ? "未找到任务" : "找到任务: " + taskInfo.getTaskCode());

        //轨迹数据逻辑判断
        guijiDatalidation(body);
        log.info("轨迹数据逻辑判断完成");

        //根据数据类型判断是否加密
        checkDataIsPassword(body);
        log.info("数据加密检查完成");

        //
        String taskSonCode = "1";
        TaskRunCarInfo taskRunCarInfo;
        if (null == taskInfo) {
            taskRunCarInfo = buildTaskRunCarInfo1(body);
            log.info("构建TaskRunCarInfo（无任务信息版）完成");
        } else {
            taskRunCarInfo = buildTaskRunCarInfo(taskInfo, body);
            log.info("构建TaskRunCarInfo（有任务信息版）完成");
        }

        log.info("准备插入TaskRunCarInfo: {}", taskRunCarInfo);
        R<TaskRunCarInfo> inserted = taskRunCarInfoService.insert(taskRunCarInfo);
        if (!inserted.isSuccess()) {
            log.error("插入TaskRunCarInfo失败: {}", inserted.getMsg());
            throw new BusinessException(inserted.getMsg());
        }

        TaskRunCarInfo dbTaskRunCarInfo = inserted.getData();
        log.info("插入TaskRunCarInfo成功，ID: {}", dbTaskRunCarInfo.getId());

        //有多个异常，要添加多条数据
        boolean isError = StringUtils.hasText(dbTaskRunCarInfo.getErrorTypeCode());
        List<TaskErrorBase> errorlist = new ArrayList<>();
        if (isError) {
            String strCodes = dbTaskRunCarInfo.getErrorTypeCode();
            String strTexts = dbTaskRunCarInfo.getTaskDataValidation();
            log.info("异常检查结果 - isError: {}, strCodes: {}, strTexts: {}", isError, strCodes, strTexts);
            String[] strCodelist = strCodes != null ? strCodes.split(",") : new String[0];
            String[] strTextlist = strTexts != null ? strTexts.split(",") : new String[0];
            int count1 = strCodelist.length;
            log.info("开始处理异常，异常数量: {}", count1);

            if (count1 > 0) {
                for (int i = 0; i < count1; i++) {
                    TaskErrorBase taskErrorBase = buildTaskErrorBase(dbTaskRunCarInfo, taskSonCode, loginUser); //1:采集
                    log.info("构建第{}个TaskErrorBase: {}", i + 1, taskErrorBase);

                    taskErrorBase.setTaskErrorText(strTextlist[i]);
                    taskErrorBase.setTaskErrorCode(strCodelist[i]);

                    log.info("准备插入TaskErrorBase");
                    R<TaskErrorBase> inserted1 = taskErrorBaseService.insert(taskErrorBase, loginUser);
                    if (!inserted1.isSuccess()) {
                        log.error("插入TaskErrorBase失败: {}", inserted1.getMsg());
                        throw new BusinessException(inserted1.getMsg());
                    }

                    BeanUtils.copyProperties(inserted1.getData(), taskErrorBase);
                    errorlist.add(taskErrorBase);
                    log.info("插入TaskErrorBase成功，ID: {}", taskErrorBase.getId());
                }
            }

            StringBuilder strErrorCodeText = new StringBuilder();
            int indexex = 0;
            int endpos = errorlist.size();
            log.info("开始组装异常代码文本，异常列表大小: {}", endpos);

            for (TaskErrorBase item : errorlist) {
                log.info("处理异常列表第{}项，ExceptionCode: {}", indexex + 1, item.getExceptionCode());
                if (indexex == endpos - 1)
                    strErrorCodeText.append(item.getExceptionCode());
                else
                    strErrorCodeText.append(item.getExceptionCode()).append(",");
                indexex++;
            }

            if (strErrorCodeText.length() > 0) {
                taskRunCarInfo.setExceptionCodes(strErrorCodeText.toString());
                log.info("更新TaskRunCarInfo的异常代码: {}", strErrorCodeText);
                taskRunCarInfoService.update(taskRunCarInfo);
            }
        }

        try {
            log.info("开始准备发送采集日志消息到RabbitMQ");

            // 更新上报状态为已发送
            dbTaskRunCarInfo.setReportStatus(EventReportStatus.REPORTED.getCode());
            log.info("设置上报状态为: {}", EventReportStatus.REPORTED.getCode());

            // 构建采集日志JSON消息
            JSONObject message = JSONObject.parseObject(JSONObject.toJSONString(taskRunCarInfo));
            log.info("创建JSON消息对象完成");

            message.put("messageType", "task_run_car_info");
            message.remove("id");
            message.put("timestamp", System.currentTimeMillis());
            message.put("dataId", taskRunCarInfo.getId().toString());

            if (taskInfo != null) {
                message.put("taskCode", taskInfo.getTaskCode());
                log.info("设置taskCode为任务信息中的: {}", taskInfo.getTaskCode());
            } else {
                message.put("taskCode", taskRunCarInfo.getTaskCode());
                log.info("设置taskCode为TaskRunCarInfo中的: {}", taskRunCarInfo.getTaskCode());
            }

            // 公司信息
            message.put("companyCode", loginUser.getCompanyCode());
            message.put("companyName", loginUser.getCompanyName());
            message.put("companyId", loginUser.getCompanyId());
            log.info("设置公司信息: CompanyCode={}, CompanyName={}, CompanyId={}",
                    loginUser.getCompanyCode(), loginUser.getCompanyName(), loginUser.getCompanyId());

            // 任务子类型（采集）
            message.put("taskSonCode", "1");
            message.put("reportStatus", dbTaskRunCarInfo.getReportStatus());

            log.info("准备发送消息到RabbitMQ: {}", message.toJSONString());
            // 发送到RabbitMQ
            taskReportMessageProducer.sendTaskRunCarReport(message);

            taskRunCarInfoService.update(dbTaskRunCarInfo);
            log.info("采集日志消息发送成功，ID: {}", dbTaskRunCarInfo.getId());

        } catch (Exception e) {
            log.error("发送采集日志消息失败，ID: {}", dbTaskRunCarInfo.getId(), e);
            // 更新上报状态为失败
            dbTaskRunCarInfo.setReportStatus(EventReportStatus.INITIAL.getCode());
            taskRunCarInfoService.update(dbTaskRunCarInfo);
        }

        log.info("开始处理异常消息发送，异常列表大小: {}", errorlist.size());

        if (isError && !errorlist.isEmpty()) {
            for (TaskErrorBase taskErrorBase : errorlist) {
                try {
                    log.info("处理异常消息发送，TaskErrorBase ID: {}", taskErrorBase.getId());

                    // 更新异常上报状态
                    taskErrorBase.setReportStatus(EventReportStatus.REPORTED.getCode());
                    // 构建异常JSON消息
                    JSONObject errorMessage = JSONObject.parseObject(JSONObject.toJSONString(taskErrorBase));
                    errorMessage.put("dataId", taskErrorBase.getId().toString());
                    errorMessage.put("messageType", "task_error_base");

                    // 关联信息
                    errorMessage.put("taskRunCarInfoId", dbTaskRunCarInfo.getId());
                    log.info("设置taskRunCarInfoId: {}", dbTaskRunCarInfo.getId());

                    // 公司信息
                    errorMessage.put("companyId", taskErrorBase.getCompanyId());
                    errorMessage.put("companyName", taskErrorBase.getCompanyName());
                    errorMessage.put("companyCode", loginUser.getCompanyCode());
                    errorMessage.put("taskSonCode", "1");
                    errorMessage.put("taskCode", dbTaskRunCarInfo.getTaskCode());
                    errorMessage.put("reportStatus", taskErrorBase.getReportStatus());

                    log.info("准备发送异常消息到RabbitMQ: {}", errorMessage.toJSONString());
                    // 发送到RabbitMQ
                    taskReportMessageProducer.sendTaskErrorReport(errorMessage);

                    taskErrorBaseService.update(taskErrorBase);
                    log.info("异常消息发送成功，ID: {}", taskErrorBase.getId());

                } catch (Exception e) {
                    log.error("发送异常消息失败，ID: {}", taskErrorBase.getId(), e);
                    // 更新异常上报状态为失败
                    taskErrorBase.setReportStatus(EventReportStatus.INITIAL.getCode());
                    taskErrorBaseService.update(taskErrorBase);
                }
            }
        }

        log.info("车端上报日志处理完成，CarVIN: {}", body.getCarVim());
    }

    public void reportTaskErrorBase(LoginUser loginUser, String taskCode, TaskErrorBase taskErrorBase, String taskSonCode, String id) {
        TaskErrorBaseReportBody taskErrorBaseReportBody = new TaskErrorBaseReportBody();
        BeanUtils.copyProperties(taskErrorBase, taskErrorBaseReportBody);
        taskErrorBaseReportBody.setDataId(taskErrorBase.getId().toString());
        taskErrorBaseReportBody.setTaskSonCode(taskSonCode);
        taskErrorBaseReportBody.setTaskCode(taskCode);
        taskErrorBaseReportBody.setTaskRunCarInfoId(id);
        taskErrorBaseReportBody.setCompanyCode(loginUser.getCompanyCode());
        //新增异常编码
        taskErrorBaseReportBody.setExceptionCode(taskErrorBase.getExceptionCode());
        taskErrorBaseClient.report(taskErrorBaseReportBody);
    }

    private TaskRunCarInfo buildTaskRunCarInfo1(EndpointRecordBody body) {
        TaskRunCarInfo taskRunCarInfo = new TaskRunCarInfo();
        taskRunCarInfo.setTaskCode(body.getTaskCode());
        taskRunCarInfo.setTaskDataType(body.getTaskDataType());
        taskRunCarInfo.setTaskDataFile(body.getTaskDataFile());
        taskRunCarInfo.setTaskDataSize(body.getTaskDataSize());
        taskRunCarInfo.setTaskDataFileType(body.getTaskDataFileType());
        taskRunCarInfo.setTaskDataDuration(body.getDataDuration());
        taskRunCarInfo.setTaskDataMileage(body.getDataMileage());
        taskRunCarInfo.setTaskFileName(body.getTaskFileName());
        taskRunCarInfo.setElectronicFenceCode(body.getFenceCode());
        taskRunCarInfo.setTaskContent(body.getTaskContent());
        taskRunCarInfo.setTaskDataFile1(body.getTaskDataFile1());
        taskRunCarInfo.setTaskCoordinate(body.getTaskCoordinate());
        taskRunCarInfo.setCarVim(body.getCarVim());
        taskRunCarInfo.setTaskUserName(body.getTaskUserName());
        taskRunCarInfo.setCarType(body.getCarType());
        if (StringUtils.hasText(body.getDataValidation())) {
            taskRunCarInfo.setTaskDataValidation(body.getDataValidation());
        }
        taskRunCarInfo.setErrorTypeCode(body.getTaskErrorCode());
        taskRunCarInfo.setErrorTypeText(body.getTaskErrorText());
        taskRunCarInfo.setReportStatus(EventReportStatus.INITIAL.getCode());
        taskRunCarInfo.setCreateTime(LocalDateTime.now());
        return taskRunCarInfo;
    }

    private TaskRunCarInfo buildTaskRunCarInfo(TaskInfo taskInfo, EndpointRecordBody body) {
        TaskRunCarInfo taskRunCarInfo = new TaskRunCarInfo();
        taskRunCarInfo.setTaskCode(body.getTaskCode());
        taskRunCarInfo.setTaskDataType(body.getTaskDataType());
        taskRunCarInfo.setTaskDataFile(body.getTaskDataFile());
        taskRunCarInfo.setTaskDataSize(body.getTaskDataSize());
        taskRunCarInfo.setTaskDataFileType(body.getTaskDataFileType());
        taskRunCarInfo.setTaskDataDuration(body.getDataDuration());
        taskRunCarInfo.setTaskDataMileage(body.getDataMileage());
        taskRunCarInfo.setTaskFileName(body.getTaskFileName());
        taskRunCarInfo.setElectronicFenceCode(body.getFenceCode());
        taskRunCarInfo.setTaskContent(body.getTaskContent());
        taskRunCarInfo.setTaskDataFile1(body.getTaskDataFile1());
        taskRunCarInfo.setTaskCoordinate(body.getTaskCoordinate());
        taskRunCarInfo.setCarVim(body.getCarVim());
        taskRunCarInfo.setTaskUserName(body.getTaskUserName());
        taskRunCarInfo.setCarType(body.getCarType());
        if (StringUtils.hasText(body.getDataValidation())) {
            taskRunCarInfo.setTaskDataValidation(body.getDataValidation());
        }
        taskRunCarInfo.setErrorTypeCode(body.getTaskErrorCode());
        taskRunCarInfo.setErrorTypeText(body.getTaskErrorText());
        taskRunCarInfo.setReportStatus(EventReportStatus.INITIAL.getCode());
        taskRunCarInfo.setCreateTime(LocalDateTime.now());
        if (!Objects.isNull(taskInfo))
            taskRunCarInfo.setTaskCode(taskInfo.getTaskCode());
        if (Objects.nonNull(taskInfo.getTaskFileType()) && !taskInfo.getTaskFileType().contains(taskRunCarInfo.getTaskDataType())) {
            taskRunCarInfo.setErrorTypeCode(appendText(taskRunCarInfo.getErrorTypeCode(), "C13"));
            //暂定
            taskRunCarInfo.setErrorTypeText(appendText(taskRunCarInfo.getTaskDataValidation(), "采集数据类型违规"));
            taskRunCarInfo.setTaskDataValidation(appendText(taskRunCarInfo.getTaskDataValidation(), "采集数据类型违规"));
        }
        return taskRunCarInfo;
    }


    public static String appendText(String target, String appendString) {
        if (!StringUtils.hasText(appendString)) {
            return target;
        }

        if (!StringUtils.hasText(target)) {
            return appendString;
        }

        return target + "," + appendString;
    }

    private TaskErrorBase buildTaskErrorBase(TaskRunCarInfo taskRunCarInfo, String strtype, LoginUser user) {
        TaskErrorBase taskErrorBase = new TaskErrorBase();
        taskErrorBase.setTaskCode(taskRunCarInfo.getTaskCode());
        taskErrorBase.setTaskSonCode(strtype);
        // taskErrorBase.setTaskErrorText(DictHelper.getDictLabel(DictTypeConstants.TASK_DATA_VALIDATION, taskRunCarInfo.getTaskDataValidation()));
        taskErrorBase.setTaskErrorText(taskRunCarInfo.getTaskDataValidation());
        if (null == taskRunCarInfo.getTaskDataValidation())
            taskErrorBase.setTaskErrorText(taskRunCarInfo.getErrorTypeText());
        taskErrorBase.setTaskErrorTime(LocalDateTime.now());
        taskErrorBase.setTaskErrorCode(taskRunCarInfo.getErrorTypeCode());
        taskErrorBase.setCarVim(taskRunCarInfo.getCarVim());
        taskErrorBase.setTaskRunCarInfoId(taskRunCarInfo.getId());
        taskErrorBase.setCompanyId(user.getCompanyId());
        taskErrorBase.setCompanyName(user.getCompanyName());
        taskErrorBase.setReportStatus(EventReportStatus.INITIAL.getCode());
        taskErrorBase.setStatus(EventStatus.ABNORMAL.getCode());
        taskErrorBase.setAppealStatus(EventAppealStatus.WAITING.getCode());
        taskErrorBase.setCreateTime(LocalDateTime.now());
        return taskErrorBase;
    }

    public Boolean endpointLogcj(Long id, LoginUser user) {
        Boolean result = false;
        do {
            if (null == id) break;
            TaskRunCarInfo taskrunitem = taskRunCarInfoService.getById(id);
            if (null == taskrunitem) break;
            EndpointRecordBody body = new EndpointRecordBody();
            body.setCarType(taskrunitem.getCarType());
            body.setCarVim(taskrunitem.getCarVim());
            body.setDataDuration(taskrunitem.getTaskDataDuration());
            body.setDataMileage(taskrunitem.getTaskDataMileage());
            body.setDataValidation(taskrunitem.getTaskDataValidation());
            body.setFenceCode(taskrunitem.getElectronicFenceCode());
            body.setTaskCode(taskrunitem.getTaskCode());
            body.setTaskContent(taskrunitem.getTaskContent());
            body.setTaskDataType(taskrunitem.getTaskDataType());
            body.setTaskDataSize(taskrunitem.getTaskDataSize());
            body.setTaskCoordinate(taskrunitem.getTaskCoordinate());
            body.setTaskFileName(taskrunitem.getTaskFileName());
            body.setTaskDataFileType(taskrunitem.getTaskDataFileType());
            body.setTaskDataFile(taskrunitem.getTaskDataFile());
            //检查采集的数据是否异常
            datavalidation(body, user);
            //轨迹数据逻辑判断
            guijiDatalidation(body);

            String strErrorText = body.getTaskErrorText();
            if (Objects.isNull(strErrorText)) break;

            taskrunitem.setErrorTypeCode(body.getTaskErrorCode());
            taskrunitem.setErrorTypeText(body.getTaskErrorText());
            taskrunitem.setTaskDataValidation(body.getTaskErrorText());
            //
            R<TaskRunCarInfo> updateitem = taskRunCarInfoService.update(taskrunitem);
            if (!updateitem.isSuccess()) {
                throw new BusinessException(updateitem.getMsg());
            }
            TaskErrorBase taskErrorBase = buildTaskErrorBase(taskrunitem, "1", user); //1:采集
            R<TaskErrorBase> inserted1 = taskErrorBaseService.insert(taskErrorBase, user);
            if (!inserted1.isSuccess()) {
                throw new BusinessException(inserted1.getMsg());
            }

            //上报政府端
            TaskRunCarInfoReportBody taskRunCarInfoReportBody = new TaskRunCarInfoReportBody();
            BeanUtils.copyProperties(updateitem, taskRunCarInfoReportBody);
            taskRunCarInfoReportBody.setDataId(id.toString());
            taskRunCarInfoReportBody.setTaskCode(taskrunitem.getTaskCode());
            R<Boolean> report = taskRunCarInfoClient.report(taskRunCarInfoReportBody);
            if (report.isSuccess()) {
                taskrunitem.setReportStatus(EventReportStatus.REPORTED.getCode());
                taskRunCarInfoService.update(taskrunitem);
            }
            TaskErrorBaseReportBody taskErrorBaseReportBody = new TaskErrorBaseReportBody();
            BeanUtils.copyProperties(taskErrorBase, taskErrorBaseReportBody);
            taskErrorBaseReportBody.setDataId(taskErrorBase.getId().toString());
            taskErrorBaseReportBody.setTaskSonCode("1");
            taskErrorBaseReportBody.setTaskCode(body.getTaskCode());
            taskErrorBaseReportBody.setTaskRunCarInfoId(id.toString());
            R<Boolean> report1 = taskErrorBaseClient.report(taskErrorBaseReportBody);
            if (report1.isSuccess()) {
                taskErrorBase.setReportStatus(EventReportStatus.REPORTED.getCode());
                taskErrorBaseService.update(taskErrorBase);
            }
            result = true;
        } while (false);
        return result;
    }

    public Boolean deleteLogCj(Long id) {
        Boolean result = false;
        TaskRunCarInfo taskrunitem = taskRunCarInfoService.getById(id);
        if (null == taskrunitem) return false;
        taskRunCarInfoClient.deleteLogCj(id);
        TaskErrorBase resitem = taskErrorBaseMapper.selectOne(Wrappers.lambdaQuery(TaskErrorBase.class)
                .eq(id != null, TaskErrorBase::getTaskRunCarInfoId, id)
        );
        if (null != resitem) {
            taskErrorBaseMapper.deleteById(resitem.getId());
        }
        Long[] ids = new Long[1];
        ids[0] = id;
        taskRunCarInfoService.deleteByIds(ids);
        taskRunCarInfoClient.deleteLogCj(id);
        return result;
    }

    private String GetFenceDataToJson(List<CaPoint> list) {
        String strText = "";
        do {
            if (null == list || list.isEmpty()) break;
            int count = list.size(), index = 0;
            strText = "POLYGON((";
            for (CaPoint point : list) {
                strText += point.getLng().toString() + " " + point.getLat().toString();
                if (!(count - 1 == index)) strText += ",";
                index++;
            }
            strText += "))";
        } while (false);
        return strText;
    }

    /**
     * 将多边形环列表转换为MULTIPOLYGON格式的WKT字符串
     *
     * @param polygonRings 多边形环列表，外层List表示多个多边形，内层List表示每个多边形的坐标点
     * @return MULTIPOLYGON格式的WKT字符串
     */
    private String GetFenceDataToJsonNew(List<List<CaPoint>> polygonRings) {
        StringBuilder strText = new StringBuilder();

        do {
            if (null == polygonRings || polygonRings.isEmpty()) {
                log.warn("GetFenceDataToJson: 多边形环列表为空");
                break;
            }

            strText.append("MULTIPOLYGON(");

            int polygonCount = 0;
            for (List<CaPoint> polygon : polygonRings) {
                if (null == polygon || polygon.size() < 3) {
                    log.warn("GetFenceDataToJson: 第{}个多边形无效，跳过", polygonCount);
                    continue;
                }

                // 每个多边形以双括号开始
                strText.append("((");

                int pointCount = 0;
                for (CaPoint point : polygon) {
                    if (null == point || null == point.getLng() || null == point.getLat()) {
                        log.warn("GetFenceDataToJson: 第{}个多边形的第{}个坐标点无效，跳过", polygonCount, pointCount);
                        continue;
                    }

                    // 格式: 经度 纬度
                    strText.append(String.format("%.12f %.12f", point.getLng(), point.getLat()));

                    pointCount++;
                    if (pointCount < polygon.size()) {
                        strText.append(",");
                    }
                }

                // 闭合多边形（首尾点相同）
                CaPoint firstPoint = polygon.get(0);
                if (firstPoint != null && firstPoint.getLng() != null && firstPoint.getLat() != null) {
                    // 检查最后一个点是否与第一个点相同，如果不同则添加第一个点以闭合多边形
                    CaPoint lastPoint = polygon.get(polygon.size() - 1);
                    if (lastPoint == null ||
                            !firstPoint.getLng().equals(lastPoint.getLng()) ||
                            !firstPoint.getLat().equals(lastPoint.getLat())) {
                        strText.append(",");
                        strText.append(String.format("%.12f %.12f", firstPoint.getLng(), firstPoint.getLat()));
                    }
                }

                // 每个多边形以双括号结束
                strText.append("))");
                polygonCount++;

                // 添加逗号分隔多个多边形（如果不是最后一个）
                if (polygonCount < polygonRings.size()) {
                    strText.append(",");
                }
            }

            strText.append(")");

            log.debug("GetFenceDataToJson: 成功转换{}个多边形为MULTIPOLYGON格式", polygonCount);

        } while (false);

        return strText.toString();
    }

    /**
     * 验证多边形环列表是否有效
     *
     * @param polygonRings 多边形环列表
     * @return 验证结果，包含错误信息（如果有效则返回null）
     */
    private String validatePolygonRings(List<List<CaPoint>> polygonRings) {
        if (null == polygonRings || polygonRings.isEmpty()) {
            return "多边形环列表为空";
        }

        int validPolygonCount = 0;

        for (int i = 0; i < polygonRings.size(); i++) {
            List<CaPoint> polygon = polygonRings.get(i);

            if (null == polygon) {
                return String.format("第%d个多边形为null", i);
            }

            if (polygon.size() < 3) {
                return String.format("第%d个多边形只有%d个点（至少需要3个点）", i, polygon.size());
            }

            // 检查所有点是否有效
            for (int j = 0; j < polygon.size(); j++) {
                CaPoint point = polygon.get(j);
                if (null == point) {
                    return String.format("第%d个多边形的第%d个点为null", i, j);
                }

                if (null == point.getLng() || null == point.getLat()) {
                    return String.format("第%d个多边形的第%d个点经纬度为null", i, j);
                }

                // 检查经纬度范围
                if (point.getLat() < -90 || point.getLat() > 90) {
                    return String.format("第%d个多边形的第%d个点纬度超出范围: %f", i, j, point.getLat());
                }

                if (point.getLng() < -180 || point.getLng() > 180) {
                    return String.format("第%d个多边形的第%d个点经度超出范围: %f", i, j, point.getLng());
                }
            }

            validPolygonCount++;
        }

        log.info("validatePolygonRings: 验证通过，包含{}个有效多边形", validPolygonCount);
        return null;
    }

    private String SaveTaskFenceToFile(String strText) throws IOException {

        String fileUrl = "";
        if (strText.isEmpty()) return fileUrl;
        //String projectDir = System.getProperty("user.dir");
        String projectDir = "/data/companyupload";//ProjectConfig.getProfile();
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
        String finelName = "adrfences.conf";
        File file = new File(directory, finelName);
        // 使用try-with-resources语句自动关闭资源
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            // 写入文本到文件
            writer.write(strText);
        } catch (IOException e) {
            return fileUrl;
        }
        fileUrl = environment.getProperty("file-local.domain") + projectDir + "/TaskFence/" + dateStr + "/" + finelName;
        return fileUrl;
    }

    private void UpdateAllCarFences(String fileUrl) {
        do {
            CarTaskFenceInfo finditem = new CarTaskFenceInfo();
            List<CarTaskFenceInfo> list = iCarTaskFenceInfoService.selectList(finditem);
            if (null == list || list.isEmpty()) break;
            for (CarTaskFenceInfo item : list) {
                item.setFileurl(fileUrl);
                iCarTaskFenceInfoService.update(item);
            }
        } while (false);
    }

    public Boolean GetAllTaskFencePz(String carVin) throws IOException {
        Boolean status = false;
        do {
            //生成当前所有已经生效的任务围栏
            LocalDateTime newtime = LocalDateTime.now();
            List<TaskFencePz> list = taskInfoService.selectTaskFencePzs(newtime);
            if (null == list || list.isEmpty()) break;
            //生成车端下发的任务围栏配置
            JSONArray jsonArray = new JSONArray();
            for (TaskFencePz item : list) {
                // 将JSONObject添加到JSONArray中
                //List<List<CaPoint>> geolists1 = GeoHelper.parseFenceData(item.getGeom(), "");
                List<List<CaPoint>> geolists1 = GeoHelper.parseFenceDataNew(item.getGeom());
                String geom = "";
                if (!geolists1.isEmpty()) geom = GetFenceDataToJsonNew(geolists1);
                if (geom.isEmpty()) continue;
                try {
                    JSONObject person = new JSONObject();
                    String fencetype = "1000";
                    if (!(null == item.getFenceType() || item.getFenceType().isEmpty()))
                        fencetype = item.getFenceType();
                    person.put("fenceType", fencetype);
                    person.put("hasVideo", false);
                    person.put("id", item.getFenceCode());
                    String taskCode = "";
                    if (!(null == item.getTaskCode() || item.getTaskCode().isEmpty())) taskCode = item.getTaskCode();
                    person.put("taskcode", taskCode);
                    person.put("platform", "C2M");
                    person.put("timeOut", 0);
                    person.put("geom", geom);
                    jsonArray.add(person);
                } catch (JSONException e) {
                    continue;
                }
            }
            String jsontext = jsonArray.toJSONString();
            if (jsontext.isEmpty()) break;
            //保存车端全量围栏配置到文件
            String fileUrl = SaveTaskFenceToFile(jsontext);
            if (!fileUrl.isEmpty()) {
                UpdateAllCarFences(fileUrl);
                status = true;
            }
        } while (false);
        return status;
    }

    public Boolean GetCarTaskPzStatus() {
        LocalDateTime now = LocalDateTime.now();
        List<TaskFencePz> activeFences = taskInfoService.selectTaskFencePzs(now);

        if (activeFences.isEmpty()) {
            // 处理无任务的情况
            return false;
        }

        // 处理有任务的情况
        return true;
    }
}