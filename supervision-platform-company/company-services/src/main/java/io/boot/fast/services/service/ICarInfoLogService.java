package io.boot.fast.services.service;
import java.util.List;
import io.boot.fast.common.domain.R;
import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.dao.domain.entity.CarInfoLog;

public interface ICarInfoLogService extends IService<CarInfoLog> {

    List<CarInfoLog> selectList(CarInfoLog car);

    R<CarInfoLog> insert(CarInfoLog car);

    R<CarInfoLog> update(CarInfoLog car);

    List<CarInfoLog> getCarInfo(String vin);

}
