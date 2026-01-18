package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.*;
import io.boot.fast.dao.domain.entity.TaskFence;
import io.boot.fast.services.domain.vo.EareVo;
import io.boot.fast.services.domain.vo.dashboard.CityCarLocation;
import io.boot.fast.dao.domain.entity.TaskRunCarInfo;
import io.boot.fast.services.domain.vo.dashboard.CityStatisticsVo;
import io.boot.fast.services.domain.vo.supervision.ListSupervisionVo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 采集车辆日志表
 */
public interface ITaskRunCarInfoService extends IService<TaskRunCarInfo> {
    /**
     * 采集车辆日志表列表接口
     *
     * @param taskRunCarInfo
     * @return
     */
    List<TaskRunCarInfo> selectList(TaskRunCarInfo taskRunCarInfo);


    /**
     * 详情接口
     *
     * @param id 主键ID
     * @return
     */
    TaskRunCarInfo detailsById(Long id);

    /**
     * 添加接口
     *
     * @param taskRunCarInfo
     * @return
     */
    R<TaskRunCarInfo> insert(TaskRunCarInfo taskRunCarInfo);

    /**
     * 更新接口
     *
     * @param taskRunCarInfo
     * @return
     */
    R<TaskRunCarInfo> update(TaskRunCarInfo taskRunCarInfo);

    /**
     * 删除接口
     *
     * @param ids 主键
     * @return
     */
    R<Void> deleteByIds(Long[] ids);

    /**
     * 大屏城市分布
     * @return
     */
    Map<String, List<CityStatisticsVo>> cityStatistics(DashboardBaseParam param);

    /**
     * 大屏车辆围栏统计
     * @return
     */
    List<TaskRunCarInfoStatisticsDto> carFenceStatistics(DashboardBaseParam param);

    /**
     * 大屏车辆获取围栏数据
     * @param param
     * @return
     */
    List<TaskRunCarInfoStatisticsDto> carFenceDataList(DashboardBaseParam param);

    /**
     * 监控报表列表
     * @param param
     * @return
     */
    List<ListSupervisionDto> listSupervision(SupervisionListParam param);

    //
    List<TaskRunCarInfoDto> listSupervisionEx(SupervisionListParam param);

    List<String> selectVinByTaskSonIdAndCarType(String taskCode, String carType);

    CarBusinessDto carBusinessStatistics(DashboardBaseParam param);

    CarBusinessDto carBusinessStatisticsEx(DashboardBaseParam param);

    //add hb 20250522
    List<ListSupervisionDto> GetAllSonTaskDataEx(SupervisionListParam param);

    List<ListSupervisionGroupByDto> GetAllSonTaskDataExGroupBy(SupervisionListParam param);
    //add hb 20250522
    Map<String, EareVo> vechicleEareMap(DashboardBaseParam param);
    //add hb 20250809
    Map<String,List<CityCarLocation>> GetCityCarPos(DashboardBaseParam param);

    List<Map<String, Object>> getCarVimByTaskCode(String taskCode);

    Integer getErrorCount();
}
