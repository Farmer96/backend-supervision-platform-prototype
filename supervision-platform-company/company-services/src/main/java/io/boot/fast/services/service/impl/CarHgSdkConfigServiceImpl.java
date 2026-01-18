package io.boot.fast.services.service.impl;


import lombok.extern.slf4j.Slf4j;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.entity.CarHgSdkConfig;
import io.boot.fast.dao.mapper.CarHgSdkConfigMapper;
import io.boot.fast.services.service.ICarHgSdkConfigService;


@Slf4j
@Service
public class CarHgSdkConfigServiceImpl extends ServiceImpl<CarHgSdkConfigMapper, CarHgSdkConfig> implements ICarHgSdkConfigService {

    @Autowired
    private CarHgSdkConfigMapper carHgSdkConfigMapper;

    @Override
    public List<CarHgSdkConfig> selectList(CarHgSdkConfig cartask)
    {
        return carHgSdkConfigMapper.selectList(getQW(cartask));
    }

    @Override
    public R<CarHgSdkConfig> insert(CarHgSdkConfig carInfo)
    {
        int i = carHgSdkConfigMapper.insert(carInfo);
        if (i > 0) {
            return R.success(carInfo);
        } else {
            return R.error("更新失败");
        }
    }

    @Override
    public R<CarHgSdkConfig> update(CarHgSdkConfig carInfo)
    {
        int i = carHgSdkConfigMapper.updateById(carInfo);
        if (i > 0) {
            return R.success(detailsById(carInfo.getId()));
        } else {
            return R.error("更新失败");
        }
    }

    @Override
    public CarHgSdkConfig detailsById(Long id) {
        return carHgSdkConfigMapper.selectById(id);
    }

    @Override
    public R<Void> deleteByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        // 2. 批量更新主表状态
        List<CarHgSdkConfig> cartasks = Arrays.stream(ids)
                .map(id -> {
                    CarHgSdkConfig taskSon = new CarHgSdkConfig();
                    taskSon.setId(id);
                    taskSon.setIsDel(DeleteStatus.DELETED.getCode());
                    return taskSon;
                })
                .collect(Collectors.toList());
        if (!this.updateBatchById(cartasks)) {
            return R.error("删除失败");
        }
        return R.success();
    }

    @Override
    public void deleteByTableId(Long taskId) {
        if (taskId == null) {
            throw new BusinessException("任务id不能为空");
        }
        CarHgSdkConfig cartask = new CarHgSdkConfig();
        cartask.setId(taskId);
        cartask.setIsDel(DeleteStatus.DELETED.getCode());
        carHgSdkConfigMapper.update(cartask, Wrappers.lambdaQuery(CarHgSdkConfig.class)
                .eq(CarHgSdkConfig::getId, taskId));
    }

    @Override
    public CarHgSdkConfig detailsByCarVin(String carvin)
    {
        CarHgSdkConfig tempitem = new CarHgSdkConfig();
        tempitem.setCarVin(carvin);
        return carHgSdkConfigMapper.selectOne(getQW(tempitem));
    }

    /**
     * 构建查询参数
     *
     * @param
     * @return
     */
    private LambdaQueryWrapper<CarHgSdkConfig> getQW(CarHgSdkConfig cartask) {
        if (cartask == null) {
            cartask = new CarHgSdkConfig();
        }
        LambdaQueryWrapper<CarHgSdkConfig> lambdaQueryWrapper = Wrappers.lambdaQuery(CarHgSdkConfig.class)
                .eq(cartask.getId() != null, CarHgSdkConfig::getId, cartask.getId())
                .eq(cartask.getCarVin() != null, CarHgSdkConfig::getCarVin, cartask.getCarVin())
                .eq(cartask.getType() != null, CarHgSdkConfig::getType, cartask.getType())
                .eq(cartask.getCarType() != null, CarHgSdkConfig::getCarType, cartask.getCarType())
                .orderByDesc(CarHgSdkConfig::getId);
        return lambdaQueryWrapper;
    }
}
