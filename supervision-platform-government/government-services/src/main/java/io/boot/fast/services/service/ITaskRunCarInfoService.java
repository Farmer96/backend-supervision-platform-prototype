package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.DashboardVehicleDto;
import io.boot.fast.dao.domain.dto.HeateCountDto;
import io.boot.fast.dao.domain.dto.SupervisionStatisticsDto;
import io.boot.fast.dao.domain.entity.TaskRunCarInfo;
import io.boot.fast.services.domain.vo.dashboard.EareVo;
import io.boot.fast.services.domain.vo.dashboard.VehicleVo;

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
     * 查询大屏车辆列表
     */
    List<DashboardVehicleDto> selectDashboardVehicle(LocalDateTime last, String areaCode);

    /**
     * 统计里程 车辆数据
     */
    Map<String,Object> countMileageAndCar(LocalDateTime last, String areaCode);

    TaskRunCarInfo selectByCompanyIdAndDataId(Long companyId, String dataId);

    List<SupervisionStatisticsDto> supervisionStatisticsByYear(LocalDateTime last ,String areaCode);

    List<String> selectVinByTaskSonIdAndCarType(String taskCode,String carType);

    Map<String,Integer> vehicleHeatMap(String areaCode);

    Map<String, Object> sumTaskDataSize(String areaCode);

    Map<String, EareVo> vechicleEareMap(LocalDateTime stime,LocalDateTime etime,String eareCode);
}
