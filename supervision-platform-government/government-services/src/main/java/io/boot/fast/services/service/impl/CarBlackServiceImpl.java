package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.dao.domain.entity.CarBlack;
import io.boot.fast.services.service.ICarBlackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CarBlackServiceImpl implements ICarBlackService {


//    @Override
//    public Map<String, Boolean> containVim(Long companyId, Set<String> carVimSet) {
//        List<CarBlack> carBlacks = carBlackMapper.selectList(Wrappers.lambdaQuery(CarBlack.class)
//                .eq(companyId != null, CarBlack::getCompanyId, companyId)
//                .in(CarBlack::getCarVim, carVimSet));
//        Set<String> stringSet = carBlacks.stream().map(CarBlack::getCarVim).collect(Collectors.toSet());
//        Map<String, Boolean> map = new HashMap<>();
//        carVimSet.stream().forEach(item -> map.put(item, stringSet.contains(item)));
//        return map;
//    }
}
