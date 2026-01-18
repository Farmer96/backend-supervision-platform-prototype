package io.boot.fast.services.facade;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.collect.Lists;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.enums.TaskFileType;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.entity.ElectronicFenceFile;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.dao.domain.entity.TaskRunCarInfo;
import io.boot.fast.dao.domain.vo.TraceAndFenceVo;
import io.boot.fast.services.helper.GeoHelper;
import io.boot.fast.services.service.IElectronicFenceFileService;
import io.boot.fast.services.service.ITaskErrorBaseService;
import io.boot.fast.services.service.ITaskRunCarInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author qq
 */
@Component
@Slf4j
public class GeoFacade {

    @Resource
    private ITaskRunCarInfoService taskRunCarInfoService;

    @Resource
    private ITaskErrorBaseService taskErrorBaseService;

    @Resource
    private IElectronicFenceFileService electronicFenceFileService;

    /**
     * 日志经纬度及对应围栏
     */
    public TraceAndFenceVo recordGeo(Long recordId) {
        if(null == recordId) { throw new BusinessException("日志不存在"); }
        TaskRunCarInfo taskRunCarInfo = taskRunCarInfoService.getById(recordId);
        if (Objects.isNull(taskRunCarInfo)) {
            throw new BusinessException("日志不存在");
        }
        return wrap(taskRunCarInfo);
    }

    /**
     * 异常日志经纬度及对应围栏
     */
    public TraceAndFenceVo eventGeo(Long errorId) {
        TaskErrorBase taskErrorBase = taskErrorBaseService.getById(errorId);
        if (Objects.isNull(taskErrorBase)) {
            throw new BusinessException("日志不存在");
        }
        return recordGeo(taskErrorBase.getTaskRunCarInfoId());
    }

    /**
     * 车辆最新轨迹及对应围栏
     */
    public TraceAndFenceVo vehicleGeo(Long companyId, String vin) {
        TaskRunCarInfo latest = taskRunCarInfoService.getOne(Wrappers.<TaskRunCarInfo>lambdaQuery()
                .eq(TaskRunCarInfo::getCompanyId, companyId)
                .eq(TaskRunCarInfo::getCarVim, vin)
                .eq(TaskRunCarInfo::getTaskDataType, TaskFileType.GEO.getCode())
                .orderByDesc(TaskRunCarInfo::getCreateTime)
                .last("limit 1"));
        if (Objects.isNull(latest)) {
            return new TraceAndFenceVo();
        }
        return wrap(latest);
    }

    private String GetFixHost(String oldHost)
    {
        String fileAddr = oldHost;
        do
        {
            int index = fileAddr.indexOf("113.204.205.26");
            if(-1 != index)
            {
                fileAddr = fileAddr.replace("113.204.205.26", "192.168.2.2");
            }
        }while(false);
        return fileAddr;
    }

    private TraceAndFenceVo wrap(@NotNull TaskRunCarInfo taskRunCarInfo) {
        List<List<CaPoint>> fence = Lists.newArrayList();
        String electronicFenceCode = taskRunCarInfo.getElectronicFenceCode();
        if (StringUtils.hasText(electronicFenceCode)) {
            List<ElectronicFenceFile> fileList = electronicFenceFileService.list(Wrappers.<ElectronicFenceFile>lambdaQuery()
                    .eq(ElectronicFenceFile::getCompanyId, taskRunCarInfo.getCompanyId())
                    .eq(ElectronicFenceFile::getFenceCode, electronicFenceCode));
            if (!CollectionUtils.isEmpty(fileList)) {
                for (ElectronicFenceFile fenceFile : fileList) {
                    String fenceAreaPoint = fenceFile.getFenceAreaPoint();
                    if (StringUtils.hasText(fenceAreaPoint)) {
                        List<CaPoint> points = JSON.parseArray(fenceAreaPoint, CaPoint.class);
                        fence.add(points.stream().map(CaPoint::convert2WGS84).collect(Collectors.toList()));
                    } else if (StringUtils.hasText(fenceFile.getFenceFileAddr())) {
                        List<List<CaPoint>> fenceList = GeoHelper.parseFence(fenceFile.getFenceFileAddr(), true);
                        if (!CollectionUtils.isEmpty(fenceList)) {
                            fence.addAll(fenceList);
                        }
                    }
                }
            }
        }
        List<CaPoint> trace = Lists.newArrayList();
        if (TaskFileType.GEO.getCode().equals(taskRunCarInfo.getTaskDataType())) {
            String tempFile = taskRunCarInfo.getTaskDataFile();
            String taskDataFile = GetFixHost(tempFile); //这里需要将host中转=
            List<CaPoint> points = GeoHelper.parseTrace(taskDataFile, false);
            if (!CollectionUtils.isEmpty(points)) {
                trace = points;
            }
        }
        return new TraceAndFenceVo(trace, fence);
    }

}
