package io.boot.fast.services.service.impl;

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
import io.boot.fast.dao.domain.entity.CarTaskFenceInfo;
import io.boot.fast.dao.mapper.CarTaskFenceInfoMapper;
import io.boot.fast.services.service.ICarTaskFenceInfoService;
import lombok.extern.slf4j.Slf4j;
import java.util.Arrays;

@Slf4j
@Service
public class CarTaskFenceInfoServiceImpl extends ServiceImpl<CarTaskFenceInfoMapper, CarTaskFenceInfo> implements ICarTaskFenceInfoService {

    @Autowired
    private CarTaskFenceInfoMapper cartaskfenceMapper;

    @Override
    public List<CarTaskFenceInfo> selectList(CarTaskFenceInfo cartask)
    {
        return cartaskfenceMapper.selectList(getQW(cartask));
    }

    @Override
    public CarTaskFenceInfo detailsById(Long id) {
        return cartaskfenceMapper.selectById(id);
    }

    @Override
    public R<Void> deleteByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        // 2. 批量更新主表状态
        List<CarTaskFenceInfo> cartasks = Arrays.stream(ids)
                .map(id -> {
                    CarTaskFenceInfo taskSon = new CarTaskFenceInfo();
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
    public void deleteByTaskId(Long taskId) {
        if (taskId == null) {
            throw new BusinessException("任务id不能为空");
        }
        CarTaskFenceInfo cartask = new CarTaskFenceInfo();
        cartask.setId(taskId);
        cartask.setIsDel(DeleteStatus.DELETED.getCode());
        cartaskfenceMapper.update(cartask, Wrappers.lambdaQuery(CarTaskFenceInfo.class)
                .eq(CarTaskFenceInfo::getId, taskId));
    }

    @Override
    public CarTaskFenceInfo detailsByCarVin(String carvin)
    {
        CarTaskFenceInfo tempitem = new CarTaskFenceInfo();
        tempitem.setCarVin(carvin);
        CarTaskFenceInfo finditem = cartaskfenceMapper.selectOne(getQW(tempitem));
        if(null == finditem || null == finditem.getFileurl() || finditem.getFileurl().isEmpty())
        {
            tempitem.setCarVin("ALL_CAR_FENCE");
            finditem = cartaskfenceMapper.selectOne(getQW(tempitem));
        }
        return finditem;
    }

    @Override
    public R<CarTaskFenceInfo> insert(CarTaskFenceInfo carInfo)
    {
        int i = cartaskfenceMapper.insert(carInfo);
        if (i > 0) {
            return R.success(carInfo);
        } else {
            return R.error("更新失败");
        }
    }

    @Override
    public R<CarTaskFenceInfo> update(CarTaskFenceInfo carInfo)
    {
        int i = cartaskfenceMapper.updateById(carInfo);
        if (i > 0) {
            return R.success(detailsById(carInfo.getId()));
        } else {
            return R.error("更新失败");
        }
    }

    /**
     * 构建查询参数
     *
     * @param
     * @return
     */
    private LambdaQueryWrapper<CarTaskFenceInfo> getQW(CarTaskFenceInfo cartask) {
        if (cartask == null) {
            cartask = new CarTaskFenceInfo();
        }
        LambdaQueryWrapper<CarTaskFenceInfo> lambdaQueryWrapper = Wrappers.lambdaQuery(CarTaskFenceInfo.class)
                .eq(cartask.getId() != null, CarTaskFenceInfo::getId, cartask.getId())
                .eq(cartask.getCarVin() != null, CarTaskFenceInfo::getCarVin, cartask.getCarVin())
                .eq(cartask.getType() != null, CarTaskFenceInfo::getType, cartask.getType())
                .eq(cartask.getCarType() != null, CarTaskFenceInfo::getCarType, cartask.getCarType())
                .orderByDesc(CarTaskFenceInfo::getId);
        return lambdaQueryWrapper;
    }
}
