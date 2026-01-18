package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.dto.*;
import io.boot.fast.dao.domain.entity.TaskRunCarInfo;
import io.boot.fast.dao.domain.vo.CarCountResult;
import io.boot.fast.dao.domain.vo.QueryCityCarPos;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface TaskRunCarInfoMapper extends BaseMapper<TaskRunCarInfo> {

    List<TaskRunCarInfoCityStatisticsDto> provinceStatistics(DashboardBaseParam param);

    List<TaskRunCarInfoCityStatisticsDto> cityStatistics(DashboardBaseParam param);

    List<TaskRunCarInfoStatisticsDto> carFenceStatistics(DashboardBaseParam param);

    List<ListSupervisionDto> listSupervision(SupervisionListParam param);

    //兼容后面的接口
    List<TaskRunCarInfoDto> listSupervisionEx(SupervisionListParam param);

    List<String> selectVinByTaskSonIdAndCarType(@Param("taskCode") String taskCode, @Param("carType") String carType);

    CarBusinessDto carBusinessStatistics(DashboardBaseParam param);

    List<TaskRunCarInfoStatisticsDto> getFenceDataForDp(DashboardBaseParam param);

    List<ListSupervisionDto> GetAllSonTaskDataEx(SupervisionListParam param);

    List<ListSupervisionGroupByDto> GetAllSonTaskDataExGroupBy(SupervisionListParam param);

    List<HeateCountDto> vehicleHeatCount(@Param("startTime") LocalDateTime startTime,
                                         @Param("endTime") LocalDateTime endTime, @Param("eareCode") String eareCode);

    List<QueryCityCarPos> getCityCarPos(DashboardBaseParam param);

    Integer queryCarRunInfoCount(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    Integer GetFenceCarCount(DashboardBaseParam param);

    List<TaskRunCarInfoDto> GetFenceCar(DashboardBaseParam param);

    //
    Integer GetFenceUseMileage(DashboardBaseParam param);

    //
    Double DashboardFacadeValueCj(DashboardBaseParam param);

    //
    Double DashboardFacadeValueCs(DashboardBaseParam param);

    //
    Double DashboardFacadeValueCl(DashboardBaseParam param);

    //
    Double DashboardFacadeValueCc(DashboardBaseParam param);

    //
    Double DashboardFacadeValueSy(DashboardBaseParam param);

    //
    Double DashboardFacadeValueGx(DashboardBaseParam param);

    //
    Double DashboardFacadeValueOut(DashboardBaseParam param);

    //
    Double DashboardFacadeValueXh(DashboardBaseParam param);

    List<TaskRunCarInfo> queryUseFenceByTaskCode(@Param("taskCode") String taskCode);

    Integer queryRunErrorCount(@Param("param") DashboardBaseParam param);

    Integer selectErrorCountWithTaskErrorBase(@Param("carVim") String carVim,
                                              @Param("taskCode") String taskCode,
                                              @Param("startTime") LocalDateTime startTime,
                                              @Param("endTime") LocalDateTime endTime,
                                              @Param("taskSonCode") String taskSonCode);

    @Select("SELECT DISTINCT task_code FROM task_run_car_info WHERE car_vim = #{carVim} ")
    List<String> selectTaskCodesByCar(@Param("carVim") String carVim);

    @Select("SELECT DISTINCT electronic_fence_code FROM task_run_car_info WHERE car_vim = #{carVim}  AND electronic_fence_code IS NOT NULL")
    List<String> selectUsedFencesByCar(@Param("carVim") String carVim);

    // 新增批量查询方法
    List<TaskRunCarInfoCityStatisticsDto> batchCityStatisticsByAreaCodes(
            @Param("areaCodes") List<String> areaCodes,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);

    List<Map<String, Object>> getCarVimByTaskCode(@Param("taskCode") String taskCode);

    List<Map<String, Object>> statisticsComplianceSummary(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );


    Integer getErrorCount();

    // 新增方法：一次查询多个时间段的车辆数
    CarCountResult getMultiplePeriodCarCount(
            @Param("areaCode") String areaCode,
            @Param("level") Integer level,
            @Param("yearStart") LocalDateTime yearStart,
            @Param("yearEnd") LocalDateTime yearEnd,
            @Param("monthStart") LocalDateTime monthStart,
            @Param("monthEnd") LocalDateTime monthEnd,
            @Param("dayStart") LocalDateTime dayStart,
            @Param("dayEnd") LocalDateTime dayEnd
    );

    Map<String, Object> businessStatisticsBatch(@Param("param") DashboardBaseParam param);

    Map<String, Object> queryAllRunErrorCount(@Param("param") DashboardBaseParam param);
}