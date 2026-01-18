package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.dto.DashboardVehicleDto;
import io.boot.fast.dao.domain.dto.HeatMapDto;
import io.boot.fast.dao.domain.dto.HeateCountDto;
import io.boot.fast.dao.domain.dto.SupervisionStatisticsDto;
import io.boot.fast.dao.domain.entity.TaskRunCarInfo;
import io.boot.fast.dao.domain.vo.QueryCityCarPos;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Mapper
public interface TaskRunCarInfoMapper extends BaseMapper<TaskRunCarInfo> {

    List<DashboardVehicleDto> selectDashboardVehicle(@Param("last") LocalDateTime last ,@Param("areaCode") String areaCode);

    Map<String, Object> countMileageAndCar(@Param("last") LocalDateTime last ,@Param("areaCode") String areaCode);


    Map<String, Object> sumTaskDataSize(@Param("areaCode") String areaCode);

    /**
     * 采集的里程总数
     *
     * @return
     */
    Integer getAllSumMileage();

    /**
     * 统计上月活跃车辆数量
     *
     * @return
     */
    Integer statisticsLastMonthCarCount();

    List<SupervisionStatisticsDto> supervisionStatisticsByYear(@Param("startTime") Date startTime, @Param("areaCode") String areaCode);

    List<String> selectVinByTaskSonIdAndCarType(@Param("taskCode") String taskCode, @Param("carType") String carType);

    List<HeatMapDto> vehicleHeatMap(@Param("areaCode") String areaCode);

    List<HeateCountDto> vehicleHeatCount(@Param("startTime") LocalDateTime startTime,@Param("endTime") LocalDateTime endTime,
    @Param("eareCode") String eareCode );

    List<QueryCityCarPos> getCityCarPos(@Param("areaCode") String areaCode);

    @Select("SELECT DISTINCT task_code FROM task_run_car_info WHERE car_vim = #{carVim} ")
    List<String> selectTaskCodesByCar(@Param("carVim") String carVim);

    @Select("SELECT DISTINCT electronic_fence_code FROM task_run_car_info WHERE car_vim = #{carVim}  AND electronic_fence_code IS NOT NULL")
    List<String> selectUsedFencesByCar(@Param("carVim") String carVim);
}