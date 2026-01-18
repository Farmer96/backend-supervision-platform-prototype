package io.boot.fast.services.service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.entity.CarTaskFenceInfo;


/**
 * 车辆的采集围栏表
 */
public interface ICarTaskFenceInfoService extends IService<CarTaskFenceInfo> {

    /**
     * 分页查询任务子表列表
     *
     * @return
     */
    List<CarTaskFenceInfo> selectList(CarTaskFenceInfo cartask);

    //
    R<CarTaskFenceInfo> insert(CarTaskFenceInfo carInfo);

    //
    R<CarTaskFenceInfo> update(CarTaskFenceInfo carInfo);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    CarTaskFenceInfo detailsById(Long id);

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    R<Void> deleteByIds(Long[] ids);

    /**
     * 根据任务id删除数据
     *
     * @param id 任务id
     * @return 结果
     */
    void deleteByTaskId(Long id);

    /*
     * 通过carvin查询详细信息
     */
    CarTaskFenceInfo detailsByCarVin(String carvin);
}
