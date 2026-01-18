package io.boot.fast.dao.mapper;

import io.boot.fast.dao.domain.dto.CarStatisticsDto;
import io.boot.fast.dao.domain.dto.QueryCarManageDto;
import io.boot.fast.dao.domain.vo.CarActiveStatisticsVo;
import io.boot.fast.dao.domain.vo.CarManageDetailsVo;
import io.boot.fast.dao.domain.vo.CarManageTasksVo;
import io.boot.fast.dao.domain.vo.QueryCarManageVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 车辆管理统计接口
 */
@Mapper
public interface CarManageMapper {

    /**
     * 查询车辆管理列表数据
     *
     * @param queryCarManageDto
     * @return
     */
    List<QueryCarManageVo> queryCarManageList(@Param("queryCarManageDto") QueryCarManageDto queryCarManageDto);

    /**
     * 统计车辆合规数量
     *
     * @return
     */
    List<CarStatisticsDto> queryCarStatistics();

    /**
     * 查询车辆活跃度
     *
     * @param queryStartTime 查询的开始时间
     * @return
     */
    List<CarActiveStatisticsVo> carActiveStatistics(@Param("queryStartTime") LocalDateTime queryStartTime);

    /**
     * 收集车辆管理详情汇总数据
     *
     * @param carVim              车辆vin码
     * @param electronicFenceCode 围栏编码
     * @param queryTime           查询时间
     * @param taskCode              任务ID
     * @return
     */
    CarManageDetailsVo carManageDetailsCollect(@Param("carVim") String carVim, @Param("electronicFenceCode") String electronicFenceCode, @Param("taskCode") String taskCode, @Param("queryTime") LocalDateTime queryTime);


    /**
     * 查询车辆的所有任务数据
     * @param carVim              车辆vin码
     * @param startTime           开始时间
     * @param endtime             结束时间
     * @return
     */
    List<CarManageTasksVo> carManageTaskCollect(@Param("carVim") String carVim,@Param("startTime") LocalDateTime startTime,@Param("endTime") LocalDateTime endtime);
}
