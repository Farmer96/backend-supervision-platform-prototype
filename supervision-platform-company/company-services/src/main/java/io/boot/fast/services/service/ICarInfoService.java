package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.api.company.model.CarListResult;
import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.entity.CarInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author qq
 */
public interface ICarInfoService extends IService<CarInfo> {

    CarInfo selectCarInfoByVin(String vin);

    String importCarList(List<CarInfo> carInfoList, String operator);

    R<Integer> add(CarInfo carInfo);

    int edit(CarInfo carInfo);

    R<Void> delete(Long[] carIds);

    List<CarListResult> carList();

    /**
     * 获取车辆启用状态
     *
     * @param carVimSet 车辆列表
     * @return
     */
    Map<String, Boolean> getCollectStatusByVim(Set<String> carVimSet);

    /**
     * 更新车辆的收集状态
     *
     * @param carVimSet     车辆列表
     * @param collectStatus 收集状态,0:关闭,1:开启
     */
    R<Void> setCollectStatusByVim(Set<String> carVimSet, Integer collectStatus);

    R<Void> setCollectStatusByGov(Set<String> carVimSet, Integer collectStatus);

}
