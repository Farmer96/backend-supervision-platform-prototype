package io.boot.fast.services.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.company.model.CarListResult;
import io.boot.fast.api.government.model.req.CarInfoReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.common.enums.YesOrNoStatus;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.dao.domain.dto.QueryCarManageDto;
import io.boot.fast.dao.domain.entity.CarInfo;
import io.boot.fast.dao.domain.entity.CarTaskFenceInfo;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.SysConfig;
import io.boot.fast.dao.domain.vo.QueryCarManageVo;
import io.boot.fast.dao.mapper.CarInfoMapper;
import io.boot.fast.dao.mapper.CarManageMapper;
import io.boot.fast.dao.mapper.SysConfigMapper;
import io.boot.fast.dao.repository.CarInfoRepository;
import io.boot.fast.services.feign.client.GovCarInfoClient;
import io.boot.fast.services.service.ICarInfoService;
import io.boot.fast.services.service.ICarTaskFenceInfoService;
import io.boot.fast.services.service.ICompanyInfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author qq
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CarInfoServiceImpl extends ServiceImpl<CarInfoMapper, CarInfo> implements ICarInfoService {
    @Resource
    private CarInfoRepository carInfoRepository;
    @Resource
    private CarInfoMapper carInfoMapper;
    @Resource
    private ICompanyInfoService companyInfoService;
    @Resource
    private GovCarInfoClient govCarInfoClient;
    @Resource
    private TransactionTemplate transactionTemplate;
    @Resource
    private ICarTaskFenceInfoService iCarTaskFenceInfoService;
    @Autowired
    private CarManageMapper carManageMapper;

    @Resource
    private SysConfigMapper sysConfigMapper;

    @Override
    public CarInfo selectCarInfoByVin(String vin) {
        LambdaQueryWrapper<CarInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CarInfo::getCarVin, vin);
        wrapper.eq(CarInfo::getIsDel, DeleteStatus.ACTIVE.getCode());
        List<CarInfo> carInfoList = carInfoMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(carInfoList)) {
            return null;
        }
        return carInfoList.get(0);
    }

    @Override
    public String importCarList(List<CarInfo> carInfoList, String operator) {
        if (CollectionUtils.isEmpty(carInfoList)) {
            throw new BusinessException("车辆导入数据不能为空");
        }
        for (CarInfo carInfo : carInfoList) {
            String carVin = carInfo.getCarVin();
            CarInfo one = selectCarInfoByVin(carVin);
            if (Objects.nonNull(one)) {
                throw new BusinessException("车架号 " + carInfo.getCarVin() + " 已存在");
            }
            carInfo.setCreator(operator);
        }
        carInfoRepository.saveAll(carInfoList);
        return "导入成功" + carInfoList.size() + "条";
    }

    @Override
    public R<Integer> add(CarInfo carInfo) {
        CarInfo one = selectCarInfoByVin(carInfo.getCarVin());
        if (Objects.nonNull(one)) {
            int errorcode = 0;
            String errortext = "";
            if (Objects.equals(one.getCollectStatus(), 0)) {
                errorcode = 5002;
                errortext = "车辆采集关闭";
            } else {
                errorcode = 5001;
                errortext = "已注册";
            }
            return R.error(errorcode, errortext); //返回错误吗5002
        }
        if (carInfo.getCollectStatus() == null) {
            carInfo.setCollectStatus(YesOrNoStatus.YES.getCode());
        }
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            carInfoRepository.save(carInfo);
            CarInfoReq carInfoReq = new CarInfoReq();
            BeanUtils.copyProperties(carInfo, carInfoReq);
            log.debug("发送车辆数据到政府端请求:{}", JSON.toJSONString(carInfoReq));
            R<Long> longR = govCarInfoClient.submitCar(carInfoReq);
            log.debug("发送车辆数据到政府端响应:{}", JSON.toJSONString(longR));
            if (longR.isSuccess()) {
                // car
                CarTaskFenceInfo finditem = new CarTaskFenceInfo();
                finditem.setCarVin(carInfo.getCarVin());
                finditem.setCarType(carInfo.getCarType());
                iCarTaskFenceInfoService.insert(finditem);
                log.info("数据发送政府端成功");
            } else {
                log.info("数据发送政府端失败:{}", JSON.toJSONString(longR));
                throw new BusinessException(longR.getMsg());
            }
        });
        return R.success(1);
    }

    @Override
    public int edit(CarInfo carInfo) {
        CarInfo one = carInfoMapper.selectById(carInfo.getId());
        if (Objects.isNull(one)) {
            throw new BusinessException("车辆不存在");
        }
        if (carInfo.getCollectStatus() == null) {
            carInfo.setCollectStatus(YesOrNoStatus.YES.getCode());
        }
        carInfo.setId(one.getId());
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            carInfoMapper.updateById(carInfo);
            CarInfoReq carInfoReq = new CarInfoReq();
            BeanUtils.copyProperties(carInfo, carInfoReq);
            log.debug("发送车辆数据到政府端请求:{}", JSON.toJSONString(carInfoReq));
            R<Long> longR = govCarInfoClient.submitCar(carInfoReq);
            log.debug("发送车辆数据到政府端响应:{}", JSON.toJSONString(longR));
            if (longR.isSuccess()) {
                log.info("数据发送政府端成功");
            } else {
                log.info("数据发送政府端失败:{}", JSON.toJSONString(longR));
                throw new BusinessException(longR.getMsg());
            }
        });
        return 1;
    }

    @Override
    public R<Void> delete(Long[] carIds) {
        // 1. 参数校验
        if (carIds == null || carIds.length == 0) {
            return R.error("删除的id列表不能为空");
        }

        // 2. 批量更新主表状态
        List<CarInfo> carInfoList = Arrays.stream(carIds)
                .map(id -> {
                    CarInfo carInfo = new CarInfo();
                    carInfo.setId(id);
                    carInfo.setIsDel(DeleteStatus.DELETED.getCode());
                    return carInfo;
                })
                .collect(Collectors.toList());

        if (!this.updateBatchById(carInfoList)) {
            return R.error("删除失败");
        }
        return R.success();
    }

    @Override
    public List<CarListResult> carList() {
        List<CarInfo> list = this.list();
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        CompanyInfo companyInfo = companyInfoService.getCompanyInfo();
        return list.stream().map(x -> {
            CarListResult result = new CarListResult();
            result.setId(x.getId());
            result.setVin(x.getCarVin());
            result.setModel(x.getCarType());
//            result.setWorkStatus(x.getCarWorkStatus());
            result.setComplianceStatus(x.getComplianceStatus());
            result.setCompanyId(companyInfo.getId());
            return result;
        }).collect(Collectors.toList());
    }

    @Override
    public Map<String, Boolean> getCollectStatusByVim(Set<String> carVimSet) {
        if (CollectionUtils.isEmpty(carVimSet)) {
            return new HashMap<>();
        }
        List<CarInfo> carInfos = carInfoMapper.selectList(Wrappers.lambdaQuery(CarInfo.class)
                .in(CarInfo::getCarVin, carVimSet)
                .select(CarInfo::getCarVin, CarInfo::getCarType));
        Map<String, Boolean> map = carInfos.stream().collect(Collectors.toMap(CarInfo::getCarVin, x -> {
            Integer collectStatus = x.getCollectStatus();
            if (collectStatus == null) {
                return Boolean.FALSE;
            }
            YesOrNoStatus from = YesOrNoStatus.from(collectStatus);
            return from.isBool();
        }, (t1, t2) -> t1));
        return map;
    }

    @Override
    public R<Void> setCollectStatusByVim(Set<String> carVimSet, Integer collectStatus) {
        SysConfig carErrorCountConfig = sysConfigMapper.selectOne(Wrappers.lambdaQuery(SysConfig.class).eq(SysConfig::getConfigKey, "car.error.count"));
        //判断是否是开启
        if (Objects.equals(collectStatus, 1)) {
            String firstCarVim = carVimSet.iterator().next();
            List<CarInfo> carInfos = carInfoMapper.selectList(Wrappers.lambdaQuery(CarInfo.class).eq(CarInfo::getCarVin, firstCarVim));
            if (!CollectionUtils.isEmpty(carInfos)) {
                CarInfo carInfo = carInfos.get(0);
                if (Objects.equals(YesOrNoStatus.YES.getCode(), carInfo.getLastClose())) {
                    return R.error("该车辆已被政府限制采集，暂无法开启采集");
                }
            }
            QueryCarManageDto queryCarManageDto = new QueryCarManageDto();
            queryCarManageDto.setCarVim(carVimSet.stream().findFirst().orElse(null));
            List<QueryCarManageVo> list = carManageMapper.queryCarManageList(queryCarManageDto);
            Integer carErrorCount = 0;
            if (carErrorCountConfig != null && carErrorCountConfig.getConfigType().equalsIgnoreCase("Y")) {
                carErrorCount = Integer.valueOf(carErrorCountConfig.getConfigValue());
            }
            if (list.get(0).getErrorCount() > carErrorCount) {
                return R.error("车辆异常数大于" + carErrorCount + "，无法开启车辆采集，可在全局配置中配置异常上限");
            }
        }
        log.debug("更新车辆的收集状态,carVimSet:{},collectStatus:{}", JSON.toJSONString(carVimSet), collectStatus);
        transactionTemplate.executeWithoutResult(status -> {
            carInfoMapper.update(null, Wrappers.lambdaUpdate(CarInfo.class)
                    .in(CarInfo::getCarVin, carVimSet)
                    .set(CarInfo::getCollectStatus, collectStatus));
            String[] array = carVimSet.toArray(new String[0]);
            log.debug("更新政府端车辆的收集状态请求,array:{}", JSON.toJSONString(array));
            R<Void> voidR = govCarInfoClient.setGovCollectStatusByVim(collectStatus, array);
            log.debug("更新政府端车辆的收集状态响应,voidR:{}", JSON.toJSONString(voidR));
            if (voidR.isSuccess()) {
                log.info("政府端更新成功");
            } else {
                log.info("政府端更新失败:{}", voidR.getMsg());
                throw new BusinessException("政府端更新失败:" + voidR.getMsg());
            }
        });
        return R.success();
    }

    @Override
    public R<Void> setCollectStatusByGov(Set<String> carVimSet, Integer collectStatus) {
        if (Objects.equals(collectStatus, 0)) {
            carInfoMapper.update(null, Wrappers.lambdaUpdate(CarInfo.class)
                    .in(CarInfo::getCarVin, carVimSet)
                    .set(CarInfo::getCollectStatus, collectStatus)
                    .set(CarInfo::getLastClose, YesOrNoStatus.YES.getCode())
                    .set(CarInfo::getLastCloseTime, LocalDateTime.now())
            );
        } else {
            carInfoMapper.update(null, Wrappers.lambdaUpdate(CarInfo.class)
                    .in(CarInfo::getCarVin, carVimSet)
                    .set(CarInfo::getCollectStatus, collectStatus)
                    .set(CarInfo::getLastClose, YesOrNoStatus.NO.getCode())
            );
        }


        return R.success();
    }
}
