package io.boot.fast.services.service;

import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.entity.CarHgSdkConfig;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ICarHgSdkConfigService extends IService<CarHgSdkConfig> {

    /**
     * 分页查询任务子表列表
     *
     * @return
     */
    List<CarHgSdkConfig> selectList(CarHgSdkConfig carinfo);

    //
    R<CarHgSdkConfig> insert(CarHgSdkConfig carInfo);

    //
    R<CarHgSdkConfig> update(CarHgSdkConfig carInfo);
    
    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    CarHgSdkConfig detailsById(Long id);

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    R<Void> deleteByIds(Long[] ids);

    /**
     * 根据id删除数据
     *
     * @param id id
     * @return 结果
     */
    void deleteByTableId(Long id);

    /*
     * 通过carvin查询详细信息
     */
    CarHgSdkConfig detailsByCarVin(String carvin);
}

