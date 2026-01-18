package io.boot.fast.services.service.impl;

import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import io.boot.fast.common.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.dao.domain.entity.CarInfoLog;
import io.boot.fast.dao.mapper.CarInfoLogMapper;
import io.boot.fast.services.service.ICarInfoLogService;


@Slf4j
@Service
@RequiredArgsConstructor
public class CarInfoLogServiceImpl extends ServiceImpl<CarInfoLogMapper,CarInfoLog> implements ICarInfoLogService {

@Autowired
CarInfoLogMapper carInfoLogMapper;

@Override
public List<CarInfoLog> selectList(CarInfoLog car)
{
    return carInfoLogMapper.selectList(getQW(car));
}

@Override
public R<CarInfoLog> insert(CarInfoLog car)
{
    car.setCreateTime(LocalDateTime.now());
    int res = carInfoLogMapper.insert(car);
    if(res > 0) return R.success(car);
    else return R.error("car_info_log insert error");
}

@Override
public R<CarInfoLog> update(CarInfoLog car)
{
    int res = carInfoLogMapper.updateById(car);
    if(res > 0) return R.success(car);
    else return R.error("car_info_log update error");
}

@Override
public List<CarInfoLog> getCarInfo(String vin)
{
    CarInfoLog temp = new CarInfoLog();
    temp.setCarVin(vin);
    return selectList(temp);
}

/**
 * 构建查询参数
 *
 * @param
 * @return
 */
private LambdaQueryWrapper<CarInfoLog> getQW(CarInfoLog cartask) {
    if (cartask == null) {
        cartask = new CarInfoLog();
    }
    LambdaQueryWrapper<CarInfoLog> lambdaQueryWrapper = Wrappers.lambdaQuery(CarInfoLog.class)
            .eq(cartask.getId() != null, CarInfoLog::getId, cartask.getId())
            .eq(cartask.getCarVin() != null, CarInfoLog::getCarVin, cartask.getCarVin())
            .orderByDesc(CarInfoLog::getId);
    return lambdaQueryWrapper;
}

}
