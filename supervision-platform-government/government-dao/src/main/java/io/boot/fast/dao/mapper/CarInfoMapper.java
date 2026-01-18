package io.boot.fast.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.boot.fast.dao.domain.dto.CarStatisticsDto;
import io.boot.fast.dao.domain.dto.QueryCarCompanyDto;
import io.boot.fast.dao.domain.dto.QueryCarManageDto;
import io.boot.fast.dao.domain.entity.CarInfo;
import io.boot.fast.dao.domain.vo.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface CarInfoMapper extends BaseMapper<CarInfo> {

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
     * @param companyId 企业ID,为空查询所有企业
     * @return
     */
    List<CarStatisticsDto> queryCarStatistics(@Param("companyId") Long companyId);

    /**
     * 查询车辆活跃度
     *
     * @param queryStartTime 查询的开始时间
     * @return
     */
    List<CarActiveStatisticsVo> carActiveStatistics(@Param("companyId") Long companyId, @Param("queryStartTime") LocalDateTime queryStartTime);

    /**
     * 收集车辆管理详情汇总数据
     *
     * @param carVim              车辆vin码
     * @param electronicFenceCode 围栏编码
     * @param queryTime           查询时间
     * @param taskCode            任务Code
     * @return
     */
    CarManageDetailsVo carManageDetailsCollect(@Param("companyId") Long companyId, @Param("carVim") String carVim, @Param("electronicFenceCode") String electronicFenceCode, @Param("taskCode") String taskCode, @Param("queryTime") LocalDateTime queryTime);


    /**
     * 查询车辆的所有任务数据
     *
     * @param carVim    车辆vin码
     * @param startTime 开始时间
     * @param endtime   结束时间
     * @return
     */
    List<CarManageTasksVo> carManageTaskCollect(@Param("companyId") Long companyId, @Param("carVim") String carVim, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endtime);

    /**
     * 查询所有企业车辆信息
     *
     * @param queryCarCompanyDto
     * @return
     */
    List<QueryCarCompanyVo> queryCarCompanyList(@Param("queryCarCompanyDto") QueryCarCompanyDto queryCarCompanyDto);
}
