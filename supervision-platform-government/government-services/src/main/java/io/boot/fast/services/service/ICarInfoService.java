package io.boot.fast.services.service;

import io.boot.fast.api.government.model.req.CarInfoReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.QueryCarCompanyDto;
import io.boot.fast.dao.domain.dto.QueryCarManageDto;
import io.boot.fast.dao.domain.entity.CarInfo;
import io.boot.fast.dao.domain.vo.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ICarInfoService {

    CarInfo selectByVinAndCompanyId(String vin, Long companyId);
    
    /**
     * 提交车辆信息到政府端
     *
     * @param carInfoReq
     * @return
     */
    R<Long> submitCar(CarInfoReq carInfoReq);

    /**
     * 查询车辆管理列表数据
     *
     * @param queryCarManageDto
     * @return
     */
    List<QueryCarManageVo> queryCarManageList(QueryCarManageDto queryCarManageDto);

    /**
     * 车辆统计
     *
     * @return
     */
    CarStatisticsVo carStatistics(Long companyId);

    /**
     * 车辆活跃统计
     *
     * @param dateType 查询类型,0:周,1:月
     */
    List<CarActiveStatisticsVo> carActiveStatistics(Long companyId, Integer dateType);

    /**
     * 车辆管理详情
     *
     * @param carVim              车辆vin码
     * @param electronicFenceCode 围栏编码
     * @param taskId              任务ID
     * @param queryTime           查询时间
     * @return
     */
    CarManageDetailsVo carManageDetails(Long companyId, String carVim, String electronicFenceCode, String taskCode, LocalDateTime queryTime);


    /**
     * 查询车辆任务列表
     *
     * @param carVim    车辆vin码
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return
     */
    List<CarManageTasksVo> carManageTasks(Long companyId, String carVim, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 查询所有企业的车辆数据
     *
     * @param queryCarManageDto
     * @return
     */
    List<QueryCarCompanyVo> queryCarCompanyList(QueryCarCompanyDto queryCarCompanyDto);

    /**
     * 获取车辆启用状态
     *
     * @param carVimSet 车辆列表
     * @return
     */
    Map<String, Boolean> getCollectStatusByVim(Long companyId, Set<String> carVimSet);

    /**
     * 更新车辆的收集状态
     *
     * @param carVimSet     车辆列表
     * @param collectStatus 收集状态,0:关闭,1:开启
     */
    void setCollectStatusByVim(Long companyId, Integer collectStatus, Set<String> carVimSet);

    void setCollectStatus(Long companyId, int collectStatus);
}
