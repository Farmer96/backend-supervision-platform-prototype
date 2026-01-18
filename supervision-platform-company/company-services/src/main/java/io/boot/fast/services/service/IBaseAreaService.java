package io.boot.fast.services.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.boot.fast.dao.domain.entity.BaseArea;
import io.boot.fast.services.domain.vo.basearea.AreaTree;
import io.boot.fast.services.domain.vo.basearea.AreaVo;

import java.util.List;

/**
 * @author qq
 */
public interface IBaseAreaService extends IService<BaseArea> {

    List<AreaTree> getAreaTree();

    List<AreaVo> getAreaList(String parentCode);

    BaseArea getByAreaCode(String areaCode);

    List<BaseArea> getAllByAreaCode(String areaCode);

    List<BaseArea> getControlAllAreaCode();

    BaseArea getAreaDataByCode(String fenceCityCode);
}
