package io.boot.fast.services.service;

import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.dao.domain.dto.QueryCarManageDto;
import io.boot.fast.dao.domain.vo.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 车辆管理统计接口
 */
public interface ICarManageService {
    /**
     * 查询车辆管理列表数据
     *
     * @param queryCarManageDto
     * @return
     */
    PageResult<QueryCarManageVo> queryCarManageList(QueryCarManageDto queryCarManageDto);

    /**
     * 车辆统计
     *
     * @return
     */
    CarStatisticsVo carStatistics();

    /**
     * 车辆活跃统计
     *
     * @param dateType 查询类型,0:周,1:月
     */
    List<CarActiveStatisticsVo> carActiveStatistics(Integer dateType);

    /**
     * 车辆管理详情
     *
     * @param carVim              车辆vin码
     * @param electronicFenceCode 围栏编码
     * @param taskCode              任务编码
     * @param queryTime           查询时间
     * @return
     */
    CarManageDetailsVo carManageDetails(String carVim, String electronicFenceCode, String taskCode, LocalDateTime queryTime);


    /**
     * 查询车辆任务列表
     * @param carVim              车辆vin码
     * @param startTime           开始时间
     * @param endTime             结束时间
     * @return
     */
    List<CarManageTasksVo> carManageTasks(String carVim,LocalDateTime startTime,LocalDateTime endTime);
}
