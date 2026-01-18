package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.dao.domain.entity.CarBlack;
import io.boot.fast.dao.mapper.CarBlackMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.service.ICarBlackService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CarBlackServiceImpl extends ServiceImpl<CarBlackMapper, CarBlack> implements ICarBlackService {

//    @Autowired
//    private CarBlackMapper carBlackMapper;

//    @Override
//    public void insertBlack(Set<String> carVimSet, LoginUser loginUser) {
//        List<CarBlack> carBlacks = carBlackMapper.selectList(Wrappers.lambdaQuery(CarBlack.class)
//                .in(CarBlack::getCarVim, carVimSet)
//                .select(CarBlack::getCarVim));
//        Set<String> collect = carBlacks.stream().map(CarBlack::getCarVim).collect(Collectors.toSet());
//        carVimSet.removeAll(collect);
//        if (CollectionUtils.isEmpty(carVimSet)) {
//            return;
//        }
//        List<CarBlack> addList = carVimSet.stream().map(carVim -> {
//            CarBlack carBlack = new CarBlack();
//            carBlack.setCarVim(carVim);
//            if (loginUser != null) {
//                carBlack.setCreatorId(loginUser.getUserId());
//                carBlack.setCreator(loginUser.getUsername());
//            }
//            carBlack.setCreateTime(LocalDateTime.now());
//            return carBlack;
//        }).collect(Collectors.toList());
//        log.debug("新增黑名单数据:{}", addList.size());
//        if (CollectionUtils.isNotEmpty(addList)) {
//            this.saveBatch(addList);
//        }
//    }
//
//    @Override
//    public void deleteBlack(Set<String> carVimSet) {
//        int delete = carBlackMapper.delete(Wrappers.lambdaUpdate(CarBlack.class)
//                .in(CarBlack::getCarVim, carVimSet));
//        log.debug("删除数据条数:{}", delete);
//    }

//    @Override
//    public Map<String, Boolean> containVim(Set<String> carVimSet) {
//        List<CarBlack> carBlacks = carBlackMapper.selectList(Wrappers.lambdaQuery(CarBlack.class)
//                .in(CarBlack::getCarVim, carVimSet));
//        Set<String> stringSet = carBlacks.stream().map(CarBlack::getCarVim).collect(Collectors.toSet());
//        Map<String, Boolean> map = new HashMap<>();
//        carVimSet.stream().forEach(item -> map.put(item, stringSet.contains(item)));
//        return map;
//    }
}
