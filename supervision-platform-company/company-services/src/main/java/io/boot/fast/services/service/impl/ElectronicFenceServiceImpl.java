package io.boot.fast.services.service.impl;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.company.model.req.ElectronicFenceFileReq;
import io.boot.fast.api.company.model.req.ElectronicFenceReq;
import io.boot.fast.api.government.model.req.ElectronicFenceFilePushReq;
import io.boot.fast.api.government.model.req.ElectronicFencePushReq;
import io.boot.fast.api.government.model.req.SubmitFlowReq;
import io.boot.fast.cache.redis.RedisService;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.domain.geo.ConvexHull;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.WktToPointsUtil;
import io.boot.fast.dao.domain.dto.*;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.domain.vo.*;
import io.boot.fast.dao.mapper.BaseAreaMapper;
import io.boot.fast.dao.mapper.ElectronicFenceFileMapper;
import io.boot.fast.dao.mapper.ElectronicFenceMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.client.ElectronicFenceClient;
import io.boot.fast.services.feign.client.FlowProcessClient;
import io.boot.fast.services.helper.GeoHelper;
import io.boot.fast.services.service.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

import static io.boot.fast.common.utils.WktToPointsUtil.convertPolygonToJson;
import static io.boot.fast.common.utils.WktToPointsUtil.parsePolygonRings;

/**
 * @author PC
 * @description 针对表【electronic_fence(电子围栏表)】的数据库操作Service实现
 * @createDate 2025-03-21 16:34:42
 */
@Slf4j
@Service
public class ElectronicFenceServiceImpl extends ServiceImpl<ElectronicFenceMapper, ElectronicFence> implements IElectronicFenceService {

    @Autowired
    private ElectronicFenceMapper electronicFenceMapper;
    @Autowired
    private ElectronicFenceFileMapper fenceFileMapper;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private IElectronicFenceFileService iElectronicFenceFileService;
    @Autowired
    private RedisService redisService;
    @Autowired
    public RedisTemplate redisTemplate;
    @Autowired
    private ISysDictTypeService iSysDictTypeService;
    @Autowired
    private FlowProcessClient flowProcessClient;
    @Autowired
    private ElectronicFenceClient electronicFenceClient;
    @Autowired
    private BaseAreaMapper baseAreaMapper;
    @Resource
    private IBaseAreaService baseAreaService;
    @Resource
    private ICompanyInfoService iCompanyInfoService;
    @Resource
    private ElectronicFenceFileMapper electronicFenceFileMapper;

    @Override
    public List<ElectronicFence> selectList(QueryElectronicFenceDto queryElectronicFenceDto) {
        List<ElectronicFence> electronicFences = electronicFenceMapper.selectElectronicFenceList(queryElectronicFenceDto.getStatus(), getQW(queryElectronicFenceDto));
        Set<String> codeSet = electronicFences.stream().map(ElectronicFence::getFenceCode).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        Set<String> existCodeSet;
        Map<String, List<ElectronicFenceFile>> fileMap;
        if (CollectionUtils.isNotEmpty(codeSet)) {
            existCodeSet = electronicFenceMapper.queryUseFenceSet(codeSet);
            List<ElectronicFenceFile> list = iElectronicFenceFileService.list(Wrappers.lambdaQuery(ElectronicFenceFile.class)
                    .in(ElectronicFenceFile::getFenceCode, codeSet));
            List<ElectronicFenceFile> electronicFenceFiles = fileConvertPoint(list);
            fileMap = electronicFenceFiles.stream().collect(Collectors.groupingBy(ElectronicFenceFile::getFenceCode));
        } else {
            existCodeSet = new HashSet<>();
            fileMap = new HashMap<>();
        }
        electronicFences.forEach(electronicFence -> {
            if (existCodeSet.contains(electronicFence.getFenceCode())) {
                electronicFence.setStatus(ElectronicFenceStatusEnum.USABLE.getStatus());
            } else {
                electronicFence.setStatus(ElectronicFenceStatusEnum.NOT_USABLE.getStatus());
            }
            if (fileMap.containsKey(electronicFence.getFenceCode())) {
                electronicFence.setFenceFileList(fileMap.get(electronicFence.getFenceCode()));
            }
            if (electronicFence.getUsableFlag() == null) {
                electronicFence.setUsableFlag(1);
            }
        });
        return electronicFences;
    }

    @Override
    public ElectronicFence detailsByFenceCode(String fenceCode) {
        ElectronicFence electronicFence = electronicFenceMapper.selectOne(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getFenceCode, fenceCode)
                .last("limit 1"));
        if (Objects.isNull(electronicFence)) {
            return new ElectronicFence();
        }
        ElectronicFenceFileDto electronicFenceFileDto = new ElectronicFenceFileDto();
        electronicFenceFileDto.setFenceCode(electronicFence.getFenceCode());
        List<ElectronicFenceFile> list = iElectronicFenceFileService.selectList(electronicFenceFileDto);
        List<ElectronicFenceFile> electronicFenceFiles = fileConvertPoint(list);
        electronicFence.setFenceFileList(electronicFenceFiles);
        boolean existFlag;
        if (StringUtils.isNotEmpty(electronicFence.getFenceCode())) {
            Set<String> existCodeSet = electronicFenceMapper.queryUseFenceSet(new HashSet<>(Collections.singletonList(electronicFence.getFenceCode())));
            existFlag = existCodeSet.contains(electronicFence.getFenceCode());
        } else {
            existFlag = false;
        }
        if (existFlag) {
            electronicFence.setStatus(ElectronicFenceStatusEnum.USABLE.getStatus());
        } else {
            electronicFence.setStatus(ElectronicFenceStatusEnum.NOT_USABLE.getStatus());
        }
        return electronicFence;
    }

    @Override
    public R<Void> deleteByFenceCode(String fenceCode) {
        if (StringUtils.isBlank(fenceCode)) {
            return R.error("围栏编码不能为空");
        }
        ElectronicFence electronicFence = electronicFenceMapper.selectOne(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getFenceCode, fenceCode)
                .last("limit 1"));
        if (electronicFence == null) {
            return R.error("围栏编码【" + fenceCode + "】没有查询到数据");
        }
        if (electronicFence.getStatus() != 0) {
            return R.error("该围栏数据已经通过，无法删除");
        }
        R<Void> execute = transactionTemplate.execute(status -> {
            //删除围栏文件表数据
            R<Void> voidR = iElectronicFenceFileService.deleteByFenceCode(fenceCode);
            if (!voidR.isSuccess()) {
                return voidR;
            }
            electronicFence.setIsDel(DeleteStatus.DELETED.getCode());
            //删除围栏表数据
            electronicFenceMapper.updateById(electronicFence);
            return R.success();
        });
        return execute;
    }

    @Override
    public R<ElectronicFence> validTimeSetting(AddElectronicFenceDto addElectronicFenceDto, LoginUser loginUser) {
        ElectronicFence electronicFence1 = electronicFenceMapper.selectOne(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getFenceCode, addElectronicFenceDto.getFenceCode())
                .last("limit 1"));
        if (electronicFence1 != null) {
            ElectronicFence updateElectronicFence = new ElectronicFence();
            BeanUtils.copyProperties(electronicFence1, updateElectronicFence);
            updateElectronicFence.setFenceEndTime(addElectronicFenceDto.getFenceEndTime());
            updateElectronicFence.setFenceStartTime(addElectronicFenceDto.getFenceStartTime());
            updateElectronicFence.setCompanyCodes(addElectronicFenceDto.getCompanyCodes());
            electronicFenceMapper.updateById(updateElectronicFence);
        }
        return R.success(electronicFence1);
    }

    @Override
    public R<ElectronicFence> insertAndUpdate(AddElectronicFenceDto addElectronicFenceDto, LoginUser loginUser) {
        log.debug("更新和保存围栏数据,addElectronicFenceDto:{},loginUser:{}", JSON.toJSONString(addElectronicFenceDto), JSON.toJSONString(loginUser));
        ElectronicFence electronicFence1 = electronicFenceMapper.selectOne(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getFenceCode, addElectronicFenceDto.getFenceCode())
                .last("limit 1"));
        if (electronicFence1 != null && addElectronicFenceDto.getId() != null) {
            if (!electronicFence1.getId().equals(addElectronicFenceDto.getId())) {
                return R.error("数据库中存在重复的围栏编码[" + addElectronicFenceDto.getFenceCode() + "],请联系管理员处理");
            }
        }
        if (electronicFence1 != null && addElectronicFenceDto.getId() == null) {
            addElectronicFenceDto.setId(electronicFence1.getId());
        }
        String fenceCode;
        if (addElectronicFenceDto.getId() != null) {
            //更新围栏表数据
            ElectronicFence electronicFence = electronicFenceMapper.selectById(addElectronicFenceDto.getId());
            if (electronicFence == null) {
                return R.error("围栏id[" + addElectronicFenceDto.getId() + "]不存在");
            }
            fenceCode = electronicFence.getFenceCode();
            ElectronicFence updateElectronicFence = new ElectronicFence();
            BeanUtils.copyProperties(addElectronicFenceDto, updateElectronicFence);
            updateElectronicFence.setUsableFlag(YesOrNoStatus.YES.getCode());
            updateElectronicFence.setUpdater(loginUser.getUsername());
            updateElectronicFence.setUpdaterId(loginUser.getUserId());
            updateElectronicFence.setUpdateTime(LocalDateTime.now());
            List<Double> outList = new ArrayList<>();
            transactionTemplate.executeWithoutResult(status -> {
                boolean bcheck = iElectronicFenceFileService.insertAndUpdate(fenceCode, addElectronicFenceDto.getFenceFileList(), outList, loginUser);
                if (outList.size() > 1) {
                    updateElectronicFence.setFenceArea(BigDecimal.valueOf(outList.get(0)));
                    updateElectronicFence.setMileage(BigDecimal.valueOf(outList.get(1)));
                }
                if (bcheck) {
                    updateElectronicFence.setFenceProcessStatus(255);
                }
                electronicFenceMapper.updateById(updateElectronicFence);
            });
        } else {
            //新增围栏表数据
            fenceCode = addElectronicFenceDto.getFenceCode();
            ElectronicFence addElectronicFence = new ElectronicFence();
            BeanUtils.copyProperties(addElectronicFenceDto, addElectronicFence);
            addElectronicFence.setFenceCode(fenceCode);
            addElectronicFence.setStatus(ElectronicFenceStatusEnum.USABLE.getStatus());
            addElectronicFence.setFenceProcessStatus(null);
            addElectronicFence.setUsableFlag(YesOrNoStatus.YES.getCode());
            if (StringUtils.isBlank(addElectronicFenceDto.getFenceName())) {
                addElectronicFence.setFenceName(fenceCode);
            }
            addElectronicFence.setCreatorId(loginUser.getUserId());
            addElectronicFence.setCreator(loginUser.getUsername());
            addElectronicFence.setCreateTime(LocalDateTime.now());
            List<Double> outList = new ArrayList<>();
            transactionTemplate.executeWithoutResult(status -> {
                boolean bcheck = iElectronicFenceFileService.insertAndUpdate(fenceCode, addElectronicFenceDto.getFenceFileList(), outList, loginUser);
                if (outList.size() > 1) {
                    addElectronicFence.setFenceArea(BigDecimal.valueOf(outList.get(0)));
                    addElectronicFence.setMileage(BigDecimal.valueOf(outList.get(1)));
                }
                if (bcheck) {
                    addElectronicFence.setFenceProcessStatus(255);
                }
                electronicFenceMapper.insert(addElectronicFence);
            });
        }
        //electronicFencePush(fenceCode);
        return R.success(detailsByFenceCode(fenceCode));
    }


    @Override
    public List<ElectronicFence> selectListForids(Long[] ids) {
        List<ElectronicFence> resList = electronicFenceMapper.selectList(Wrappers.lambdaQuery(ElectronicFence.class).in(ElectronicFence::getId, ids));
        for (ElectronicFence item : resList) {
            List<ElectronicFenceFile> subList = fenceFileMapper.selectList(Wrappers.lambdaQuery(ElectronicFenceFile.class).in(ElectronicFenceFile::getFenceCode, item.getFenceCode()));
            if (subList.size() > 0) {
                item.setFenceFileList(subList);
            }
        }
        return resList;
    }

    @Override
    public List<ElectronicFence> selectListForCodes(String[] fenceCodes) {
        List<ElectronicFence> resList = electronicFenceMapper.selectList(Wrappers.lambdaQuery(ElectronicFence.class).in(ElectronicFence::getFenceCode, fenceCodes));
        for (ElectronicFence item : resList) {
            List<ElectronicFenceFile> subList = fenceFileMapper.selectList(Wrappers.lambdaQuery(ElectronicFenceFile.class).in(ElectronicFenceFile::getFenceCode, item.getFenceCode()));
            if (subList.size() > 0) {
                item.setFenceFileList(subList);
            }
        }
        return resList;
    }

    @Override
    public List<ElectronicFence> selectListForCodes(Set<String> fenceCodes) {
        List<ElectronicFence> resList = electronicFenceMapper.selectList(Wrappers.lambdaQuery(ElectronicFence.class).in(ElectronicFence::getFenceCode, fenceCodes));
        for (ElectronicFence item : resList) {
            List<ElectronicFenceFile> subList = fenceFileMapper.selectList(Wrappers.lambdaQuery(ElectronicFenceFile.class).in(ElectronicFenceFile::getFenceCode, item.getFenceCode()));
            if (subList.size() > 0) {
                item.setFenceFileList(subList);
            }
        }
        return resList;
    }

    @Override
    public R<Void> caculeFence(String fenceCode) {
        int result = 0;
        do {
            ElectronicFence electronicFence = electronicFenceMapper.selectOne(Wrappers.lambdaQuery(ElectronicFence.class)
                    .eq(ElectronicFence::getFenceCode, fenceCode)
                    .last("limit 1"));
            if (null == electronicFence || null == electronicFence.getId()) {
                result = 1;
                break;
            }
            //更新围栏表数据
            double mEare = 0.0, mLength = 0.0;
            List<ElectronicFenceFile> fileList = fenceFileMapper.selectList(Wrappers.lambdaQuery(ElectronicFenceFile.class).
                    eq(ElectronicFenceFile::getFenceCode, fenceCode));
            if (null == fileList || fileList.isEmpty()) {
                result = 2;
                break;
            }
            for (ElectronicFenceFile item : fileList) {
                List<List<CaPoint>> geolists = GeoHelper.parseFenceData(item.getFenceAreaPoint(), "");
                if (geolists.isEmpty()) continue;
                List<CaPoint> points = geolists.get(0);
                mEare += ConvexHull.planarPolygonAreaMeters(points);
                mLength += ConvexHull.longestDistance(points);
            }
            electronicFence.setFenceArea(BigDecimal.valueOf(mEare / 10));
            electronicFence.setMileage(BigDecimal.valueOf(mLength));
            electronicFenceMapper.updateById(electronicFence);

            electronicFencePush(fenceCode);
            detailsByFenceCode(fenceCode);
        } while (false);
        if (result > 0) {
            return R.error("");
        } else {
            return R.success();
        }
    }

    @Override
    public R<Void> closeFence(String fenceCode) {
        ElectronicFence electronicFence = electronicFenceMapper.selectOne(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getFenceCode, fenceCode)
                .last("limit 1"));
        if (electronicFence == null) {
            return R.error("围栏ID不存在");
        }
        transactionTemplate.executeWithoutResult(status -> {
            electronicFenceMapper.update(null, Wrappers.lambdaUpdate(ElectronicFence.class)
                    .eq(ElectronicFence::getId, electronicFence.getId())
                    .set(ElectronicFence::getUsableFlag, YesOrNoStatus.NO.getCode()));
            R<Void> voidR = electronicFenceClient.closeFence(fenceCode);
        });
        return R.success();
    }

    @Override
    public R<Void> openFence(String fenceCode) {
        ElectronicFence electronicFence = electronicFenceMapper.selectOne(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getFenceCode, fenceCode)
                .last("limit 1"));
        if (electronicFence == null) {
            return R.error("围栏ID不存在");
        }
        if (Objects.equals(YesOrNoStatus.YES.getCode(), electronicFence.getLastClose())) {
            return R.error("该围栏已被政府限制使用，暂无法开启围栏");
        }
        transactionTemplate.executeWithoutResult(status -> {
            electronicFenceMapper.update(null, Wrappers.lambdaUpdate(ElectronicFence.class)
                    .eq(ElectronicFence::getId, electronicFence.getId())
                    .set(ElectronicFence::getUsableFlag, YesOrNoStatus.YES.getCode()));
            R<Void> voidR = electronicFenceClient.openFence(fenceCode);
        });
        return R.success();
    }

    @Override
    public R<Void> closeAllFence(String fenceType) {
        transactionTemplate.executeWithoutResult(status -> {
            electronicFenceMapper.update(null, Wrappers.lambdaUpdate(ElectronicFence.class)
                    .eq(null != fenceType, ElectronicFence::getFenceType, Integer.valueOf(fenceType))
                    .set(ElectronicFence::getUsableFlag, YesOrNoStatus.NO.getCode()));
            electronicFenceClient.closeAllFence(fenceType);

        });
        return R.success();
    }

    //围栏统计预览
    @Override
    public R<FenceDataStatisticsVo> fenceStatistics(String areaCode, Integer fenceType) {
        //围栏状态字典
        List<SysDictData> wlStatusList = iSysDictTypeService.selectDictDataByType("wl_status");
        if (CollectionUtils.isEmpty(wlStatusList)) {
            return R.error("没有查询到围栏状态字典");
        }
        Map<Integer, String> map = wlStatusList.stream()
                .filter(wlStatus -> !StringUtils.equals("201", wlStatus.getDictValue()))
                .filter(wlStatus -> !StringUtils.equals("204", wlStatus.getDictValue()))
                .collect(Collectors.toMap(s -> Integer.valueOf(s.getDictValue()), SysDictData::getStatus, (t1, t2) -> t1));
        FenceAreaCountDto fenceStatisticsByAreaCode = electronicFenceMapper.fenceStatisticsByAreaCode(areaCode, fenceType);
        FenceDataStatisticsVo fenceDataStatisticsVo = new FenceDataStatisticsVo();
        //围栏数量
//        Integer fenceCount = this.count();
        Integer fenceCount = fenceStatisticsByAreaCode.getFenceAreaCount();
        //围栏面积
        BigDecimal fenceMileage = fenceStatisticsByAreaCode.getFenceMileageSum();
        fenceDataStatisticsVo.setFenceMileageSum(fenceMileage);
        fenceDataStatisticsVo.setFenceAreaSum(fenceStatisticsByAreaCode.getFenceAreaSum());
        fenceDataStatisticsVo.setFenceCount(fenceCount);
        //使用的围栏数量
        Integer useFenceCount = electronicFenceMapper.useFenceCount(areaCode, fenceType);
        //未使用的围栏数量
        int notUseFenceCount = fenceCount - useFenceCount;
        if (notUseFenceCount < 0) {
            notUseFenceCount = 0;
        }
        List<FenceEnableProportionVo> fenceEnableProportionList = new ArrayList<>();
        Integer finalNotUseFenceCount = notUseFenceCount;
        map.forEach((key, value) -> {
            FenceEnableProportionVo fenceEnableProportionVo = new FenceEnableProportionVo();
            fenceEnableProportionVo.setName(key.toString());
            if (key.equals(202)) {
                fenceEnableProportionVo.setValue(useFenceCount);
            }
            if (key.equals(203)) {
                fenceEnableProportionVo.setValue(finalNotUseFenceCount);
            }
            fenceEnableProportionList.add(fenceEnableProportionVo);
        });
        fenceDataStatisticsVo.setFenceEnableProportionList(fenceEnableProportionList);
        return R.success(fenceDataStatisticsVo);
    }

    @Override
    public R<FenceProvinceAreaCountVo> fenceProvinceAreaCountList(String areaCode, Integer fenceType, LocalDateTime startTime, LocalDateTime endTime) {
        Integer level = 1;
        if (StringUtils.isNotBlank(areaCode)) {
            //查询层级
            BaseArea baseArea = baseAreaMapper.selectOne(Wrappers.lambdaQuery(BaseArea.class)
                    .eq(BaseArea::getAreaCode, areaCode)
                    .last("limit 1"));
            if (baseArea == null) {
                return R.error("无法识别区域编码[" + areaCode + "]");
            }
            BaseArea sonArea = baseAreaMapper.selectOne(Wrappers.lambdaQuery(BaseArea.class)
                    .eq(BaseArea::getParentCode, areaCode)
                    .isNotNull(BaseArea::getParentCode)
                    .last("limit 1"));
            if (sonArea != null) {
                level = sonArea.getLevel();
            }
        }
        log.debug("查询的参数,areaCode:{},level:{}", areaCode, level);
        List<FenceAreaCountDto> areaCountDtoList = electronicFenceMapper.fenceProvinceAreaCountList(areaCode, fenceType, level, startTime, endTime);
        List<String> provinceList = areaCountDtoList.stream().map(FenceAreaCountDto::getAreaName).collect(Collectors.toList());
        List<BigDecimal> areaList = areaCountDtoList.stream().map(FenceAreaCountDto::getFenceAreaSum).collect(Collectors.toList());
        List<BigDecimal> mileageList = areaCountDtoList.stream().map(FenceAreaCountDto::getFenceMileageSum).collect(Collectors.toList());
        List<Integer> countList = areaCountDtoList.stream().map(FenceAreaCountDto::getFenceAreaCount).collect(Collectors.toList());
        FenceProvinceAreaCountVo fenceProvinceAreaCountVo = new FenceProvinceAreaCountVo();
        fenceProvinceAreaCountVo.setProvinceList(provinceList);
        fenceProvinceAreaCountVo.setAreaList(areaList);
        fenceProvinceAreaCountVo.setMileageList(mileageList);
        fenceProvinceAreaCountVo.setCountList(countList);
        return R.success(fenceProvinceAreaCountVo);
    }

    private boolean CheckFenceData(List<Polygon> polygons, Polygon curPolygon) {
        boolean bCheck = true;
        do {

        } while (false);
        return bCheck;
    }

    private void InsertFenceTable(AddElectroincFenceListDto item, LoginUser loginUser) {
        do {
            ElectronicFence electronicFence = detailsByFenceCode(item.getFenceCode());
            if (electronicFence != null) {
                break; //已经存在围栏不用添加
            }
            ElectronicFence addfence = new ElectronicFence();
            addfence.setFenceChkType(item.getFenceChkType());
            addfence.setFenceCode(item.getFenceCode());
            addfence.setFenceType(item.getFenceType());
            addfence.setFenceArea(item.getFenceArea());
            addfence.setMileage(item.getMileage());
            addfence.setFenceCityName(item.getFenceCityName());
            addfence.setFenceCityCode(item.getFenceCityCode());
            addfence.setFenceType1(item.getFenceType1());
            addfence.setFenceType2(item.getFenceType2());
            addfence.setFenceType3(item.getFenceType3());
            if (StringUtils.isBlank(item.getFenceName())) {
                addfence.setFenceName(item.getFenceCode());
            }
            List<AddElectronicFenceFileDto> newfencefilelist = new ArrayList<>();
            AddElectronicFenceFileDto newfencefile = new AddElectronicFenceFileDto();
            newfencefile.setFenceAreaPoint(item.getFenceAreaPoint());
            newfencefile.setFenceFileType(702);
            newfencefilelist.add(newfencefile);
            List<Double> outList = new ArrayList<>();
            transactionTemplate.executeWithoutResult(status -> {
                iElectronicFenceFileService.insertAndUpdate(item.getFenceCode(), newfencefilelist, outList, loginUser);
                electronicFenceMapper.insert(addfence);
            });
            electronicFencePush(item.getFenceCode());
        } while (false);
    }

    @Override
    public List<InputTaskFenceDto> CheckInPutFenceData(String[] fenceList) {
        List<String> tempList = new ArrayList<>(Arrays.asList(fenceList));
        List<InputTaskFenceDto> reslist = new ArrayList<>();
        List<ElectronicFence> electronicFenceList = electronicFenceMapper.selectList(Wrappers.lambdaQuery(ElectronicFence.class)
                .in(ElectronicFence::getFenceCode, tempList));
        if (null == electronicFenceList || electronicFenceList.isEmpty()) return null;
        Map<String, List<ElectronicFenceFile>> fenceFilesMap = new HashMap<>();
        Set<String> fenceCodeSet = electronicFenceList.stream()
                .map(ElectronicFence::getFenceCode)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toSet());

        if (!fenceCodeSet.isEmpty()) {
            // 查询所有围栏对应的文件数据
            List<ElectronicFenceFile> allFenceFiles = fenceFileMapper.selectList(
                    Wrappers.lambdaQuery(ElectronicFenceFile.class)
                            .in(ElectronicFenceFile::getFenceCode, fenceCodeSet)
                            .orderByAsc(ElectronicFenceFile::getId)
            );

            // 按 fenceCode 分组
            fenceFilesMap = allFenceFiles.stream()
                    .filter(file -> StringUtils.isNotBlank(file.getFenceAreaPoint()))
                    .collect(Collectors.groupingBy(ElectronicFenceFile::getFenceCode));
        }
        for (ElectronicFence item : electronicFenceList) {
            InputTaskFenceDto newItem = new InputTaskFenceDto();
            newItem.setEareCode(item.getFenceCityCode());
            newItem.setEareName(item.getFenceCityName());
            newItem.setFenceCode(item.getFenceCode());
            newItem.setFenceType(item.getFenceType());
            newItem.setFenceType1(item.getFenceType1());
            newItem.setStatus(Short.valueOf("1"));
            String fenceData = getFenceData(item.getFenceCode(), fenceFilesMap);
            int verifyStatus = 0;
            if (CheckFenceDataNew1(fenceData))
                verifyStatus = 1;
            newItem.setFenceData(fenceData);
            newItem.setVerifyStatus(verifyStatus); //围栏检查结果
            //围栏使用状态
            newItem.setUseStatus(ElectronicFenceStatusEnum.NOT_USABLE.getIntCode());
            reslist.add(newItem);
        }
        return reslist;
    }


    @Override
    public void insetTaskFence(List<TaskFence> taskFenceList) {
        if (CollectionUtils.isEmpty(taskFenceList)) {
            return;
        }

        // 获取所有已存在的围栏编码
        Map<String, List<ElectronicFence>> existingFenceMap = electronicFenceMapper.selectList(Wrappers.lambdaQuery(ElectronicFence.class))
                .stream().collect(Collectors.groupingBy(ElectronicFence::getFenceCode));

        CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();

        for (TaskFence taskFence : taskFenceList) {
            if (existingFenceMap.containsKey(taskFence.getFenceCode())) {
                List<ElectronicFence> electronicFenceList = existingFenceMap.get(taskFence.getFenceCode());
                updateElectronicFence(electronicFenceList.get(0), taskFence);
            } else {
                insertElectronicFence(taskFence, companyInfo);
            }
        }
    }

    private void insertElectronicFence(TaskFence taskFence, CompanyInfo companyInfo) {
        // 插入 ElectronicFence
        ElectronicFence electronicFence = new ElectronicFence();
        BeanUtils.copyProperties(taskFence, electronicFence);
        electronicFence.setCreateTime(LocalDateTime.now());
        electronicFence.setFenceCityCode(taskFence.getEareCode());
        electronicFence.setFenceCityName(taskFence.getEareName());
        electronicFence.setFenceCode(taskFence.getFenceCode());
        electronicFence.setFenceName(taskFence.getFenceCode());
        electronicFence.setFenceProcessStatus(ProcessStatus.SQTG.getCode());
        electronicFence.setFenceType(FenceTypeEnum.MYSELWL.getIntCode());
        electronicFence.setStatus(ElectronicFenceStatusEnum.NOT_USABLE.getStatus());
        electronicFence.setUsableFlag(1);
        electronicFence.setIsPre(1);
        electronicFence.setCompanyCodes(companyInfo.getCompanyCode());
        electronicFenceMapper.insert(electronicFence);

        // 插入 ElectronicFenceFile
        insertElectronicFenceFile(taskFence);
    }

    private void updateElectronicFence(ElectronicFence existingFence, TaskFence taskFence) {
        // 更新 ElectronicFence
        if (existingFence != null && existingFence.getFenceType().equals(FenceTypeEnum.MYSELWL.getIntCode())) {
            ElectronicFence electronicFence = new ElectronicFence();
            BeanUtils.copyProperties(taskFence, electronicFence);
            electronicFence.setId(existingFence.getId());
            electronicFence.setUpdateTime(LocalDateTime.now());
            electronicFence.setFenceCityCode(taskFence.getEareCode());
            electronicFence.setFenceCityName(taskFence.getEareName());
            electronicFence.setFenceArea(taskFence.getFenceArea());
            electronicFence.setMileage(taskFence.getMileage());
            electronicFenceMapper.updateById(electronicFence);
            // 更新或插入 ElectronicFenceFile
            updateOrInsertElectronicFenceFile(taskFence);
        }
    }

    private void insertElectronicFenceFile(TaskFence taskFence) {
        if (Strings.isBlank(taskFence.getFenceData())) {
            return;
        }
        JSONArray jsonArray = WktToPointsUtil.convertJsonStringToJsonArray(taskFence.getFenceData());
        if (jsonArray != null) {
            for (int i = 0; i < jsonArray.size(); i++) {
                ElectronicFenceFile electronicFenceFile = new ElectronicFenceFile();
                electronicFenceFile.setCreateTime(LocalDateTime.now());
                electronicFenceFile.setFenceAreaPoint(jsonArray.getString(i));
                electronicFenceFile.setFenceCode(taskFence.getFenceCode());
                electronicFenceFile.setFenceFileType(702);
                electronicFenceFileMapper.insert(electronicFenceFile);
            }
        }
    }

    private void updateOrInsertElectronicFenceFile(TaskFence taskFence) {
        LambdaQueryWrapper<ElectronicFenceFile> fileWrapper = new LambdaQueryWrapper<>();
        fileWrapper.eq(ElectronicFenceFile::getFenceCode, taskFence.getFenceCode());
        List<ElectronicFenceFile> electronicFenceFiles = electronicFenceFileMapper.selectList(fileWrapper);
        List<Long> existingFileIds = electronicFenceFiles.stream().map(ElectronicFenceFile::getId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(existingFileIds)) {
            electronicFenceFileMapper.deleteBatchIds(existingFileIds);
        }
        insertElectronicFenceFile(taskFence);
    }

    @Override
    public R<ElectronicFence> saveFence(AddElectronicFenceDto addElectronicFenceDto, LoginUser loginUser) {
        log.debug("更新和保存围栏数据,addElectronicFenceDto:{},loginUser:{}", JSON.toJSONString(addElectronicFenceDto), JSON.toJSONString(loginUser));
        ElectronicFence electronicFence1 = electronicFenceMapper.selectOne(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getFenceCode, addElectronicFenceDto.getFenceCode())
                .last("limit 1"));
        if (electronicFence1 != null && addElectronicFenceDto.getId() != null) {
            if (!electronicFence1.getId().equals(addElectronicFenceDto.getId())) {
                return R.error("数据库中存在重复的围栏编码[" + addElectronicFenceDto.getFenceCode() + "],请联系管理员处理");
            }
        }
        if (electronicFence1 != null && addElectronicFenceDto.getId() == null) {
            addElectronicFenceDto.setId(electronicFence1.getId());
        }

        //新增围栏表数据
        String fenceCode = addElectronicFenceDto.getFenceCode();
        ElectronicFence addElectronicFence = new ElectronicFence();
        BeanUtils.copyProperties(addElectronicFenceDto, addElectronicFence);
        addElectronicFence.setFenceCode(fenceCode);
        addElectronicFence.setStatus(ElectronicFenceStatusEnum.USABLE.getStatus());
        addElectronicFence.setFenceProcessStatus(null);
        addElectronicFence.setUsableFlag(YesOrNoStatus.YES.getCode());
        if (StringUtils.isBlank(addElectronicFenceDto.getFenceName())) {
            addElectronicFence.setFenceName(fenceCode);
        }
        addElectronicFence.setIsPre(1);
        addElectronicFence.setCreatorId(loginUser.getUserId());
        addElectronicFence.setCreator(loginUser.getUsername());
        addElectronicFence.setCreateTime(LocalDateTime.now());
        addElectronicFence.setFenceProcessStatus(300);
        List<Double> outList = new ArrayList<>();
        transactionTemplate.executeWithoutResult(status -> {
            List<AddElectronicFenceFileDto> fenceFileList = new ArrayList<>();
            AddElectronicFenceFileDto fenceFileDto = new AddElectronicFenceFileDto();
            fenceFileDto.setFenceAreaPoint(addElectronicFenceDto.getFenceData());
            fenceFileDto.setFenceFileType(702);
            fenceFileList.add(fenceFileDto);
            addElectronicFenceDto.setFenceFileList(fenceFileList);
            boolean bcheck = iElectronicFenceFileService.insertAndUpdate(fenceCode, addElectronicFenceDto.getFenceFileList(), outList, loginUser);
            if (outList.size() > 1) {
                addElectronicFence.setFenceArea(BigDecimal.valueOf(outList.get(0)));
                addElectronicFence.setMileage(BigDecimal.valueOf(outList.get(1)));
            }
            if (bcheck) {
                addElectronicFence.setFenceProcessStatus(255);
            }
            electronicFenceMapper.insert(addElectronicFence);
        });
        return R.success(detailsByFenceCode(fenceCode));
    }

    @Override
    public R<List<InputTaskFenceDto>> exportFenceFile(MultipartFile fencefile) {
        // 1. 参数校验前置
        if (fencefile == null || fencefile.isEmpty()) {
            return R.error("请选择要上传的文件");
        }

        List<InputTaskFenceDto> reslist = new ArrayList<>();
        List<ElectronicFence> newFenceList = new ArrayList<>();
        ObjectMapper objectMapper = new ObjectMapper();

        try (InputStream inputStream = fencefile.getInputStream();
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

            // 2. 使用更高效的字符串拼接方式
            StringBuilder contentBuilder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                contentBuilder.append(line);
            }
            String content = contentBuilder.toString();
            // 4. 使用类型引用替代数组转换（更安全）
            InputElectronicFenceFile[] jsonmap = objectMapper.readValue(
                    content,
                    new TypeReference<InputElectronicFenceFile[]>() {
                    }
            );

            // 5. 并行流处理提高性能（根据数据量选择）
            List<InputElectronicFenceFile> fileList = Arrays.asList(jsonmap);

            // 根据数据量选择处理方式
            if (fileList.size() > 100) {
                fileList.parallelStream().forEach(item -> processFenceItem(item, reslist, newFenceList));
            } else {
                fileList.forEach(item -> processFenceItem(item, reslist, newFenceList));
            }

            // 6. 同步到企业端
            if (!newFenceList.isEmpty()) {
                // DownFenceData(newFenceList); // 同步到企业端
            }

        } catch (JsonProcessingException e) {
            log.error("JSON解析失败: {}", e.getOriginalMessage());
            return R.error("JSON格式错误: " + e.getOriginalMessage());
        } catch (IOException e) {
            log.error("文件读取失败: {}", e.getMessage());
            return R.error("文件处理失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("处理文件时发生未知错误: {}", e.getMessage());
            return R.error("系统错误: " + e.getMessage());
        }

        return R.success(reslist);
    }

    @Override
    public R<List<InputTaskFenceDto>> inputFenceFiles(List<String> fenceFiles) {
        return null;
    }

    @Override
    public R<Void> openFenceByGov(String fenceCode) {
        ElectronicFence electronicFence = electronicFenceMapper.selectOne(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getFenceCode, fenceCode)
                .last("limit 1"));
        if (electronicFence == null) {
            return R.error("围栏ID不存在");
        }
        transactionTemplate.executeWithoutResult(status -> {
            electronicFenceMapper.update(null, Wrappers.lambdaUpdate(ElectronicFence.class)
                    .eq(ElectronicFence::getId, electronicFence.getId())
                    .set(ElectronicFence::getUsableFlag, YesOrNoStatus.YES.getCode())
                    .set(ElectronicFence::getLastClose, YesOrNoStatus.NO.getCode())
            );
        });
        return R.success();
    }

    @Override
    public R<Void> closeFenceByGov(String fenceCode) {
        ElectronicFence electronicFence = electronicFenceMapper.selectOne(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getFenceCode, fenceCode)
                .last("limit 1"));
        if (electronicFence == null) {
            return R.error("围栏ID不存在");
        }
        transactionTemplate.executeWithoutResult(status -> {
            electronicFenceMapper.update(null, Wrappers.lambdaUpdate(ElectronicFence.class)
                    .eq(ElectronicFence::getId, electronicFence.getId())
                    .set(ElectronicFence::getUsableFlag, YesOrNoStatus.NO.getCode())
                    .set(ElectronicFence::getLastClose, YesOrNoStatus.YES.getCode())
                    .set(ElectronicFence::getLastCloseTime, LocalDateTime.now())
            );
        });
        return R.success();
    }

    @Override
    public R<Void> closeAllFenceByGov(String fenceType) {
        transactionTemplate.executeWithoutResult(status -> {
            electronicFenceMapper.update(null, Wrappers.lambdaUpdate(ElectronicFence.class)
                    .eq(StringUtils.isNotBlank(fenceType), ElectronicFence::getFenceType, Integer.valueOf(fenceType))
                    .set(ElectronicFence::getUsableFlag, YesOrNoStatus.NO.getCode())
                    .set(ElectronicFence::getLastClose, YesOrNoStatus.YES.getCode())
                    .set(ElectronicFence::getLastCloseTime, LocalDateTime.now())
            );

        });
        return R.success();
    }

    // 提取处理逻辑到独立方法
    private void processFenceItem(InputElectronicFenceFile item,
                                  List<InputTaskFenceDto> reslist,
                                  List<ElectronicFence> newFenceList) {
        InputTaskFenceDto newitem = new InputTaskFenceDto();
        newitem.setFenceCode(item.getId());
        newitem.setFenceType(item.getFenceType());
        newitem.setVerifyStatus(1);
        newitem.setFenceData(item.getGeom());

        reslist.add(newitem);

        try {
            ElectronicFence resItem = SaveGovFenceData(item);
            if (resItem != null) {
                newFenceList.add(resItem);
            }
        } catch (Exception e) {
            log.error("保存电子围栏数据失败: {}", e.getMessage());
        }
    }

    private ElectronicFence SaveGovFenceData(InputElectronicFenceFile inputFence) {
        ElectronicFence outfence = null;
        do {
            if (null == inputFence.getGeom()) break;
            String fenceData = inputFence.getGeom();
            //解析geo
            List<List<CaPoint>> tmpList = GeoHelper.parseFenceData(fenceData, null);
            if (null == tmpList) break;
            String strGeo = GeoHelper.MakeFenceData(tmpList.get(0));
            if (strGeo.isEmpty()) break;
            outfence = new ElectronicFence();
            outfence.setFenceCode(inputFence.getId());
            outfence.setFenceName(inputFence.getId());
            double tmp_eare = ConvexHull.planarPolygonAreaMeters(tmpList.get(0));
            outfence.setFenceArea(new BigDecimal(tmp_eare).setScale(2, RoundingMode.HALF_UP));
            double tmp_length = ConvexHull.longestDistance(tmpList.get(0));
            outfence.setMileage(new BigDecimal(tmp_length).setScale(2, RoundingMode.HALF_UP));
            outfence.setFenceCityCode("500300");
            outfence.setFenceCityName("重庆市两江新区");
            outfence.setFenceType(102);
            outfence.setCreateTime(LocalDateTime.now());
            outfence.setUpdateTime(LocalDateTime.now());
            int i = electronicFenceMapper.insert(outfence);
            if (i < 1) break;
            ElectronicFenceFile newitem1 = new ElectronicFenceFile();
            newitem1.setFenceAreaPoint(strGeo);
            newitem1.setFenceCode(outfence.getFenceCode());
            newitem1.setFenceFileType(702);
            newitem1.setCreateTime(LocalDateTime.now());
            newitem1.setUpdateTime(LocalDateTime.now());
            iElectronicFenceFileService.insert(newitem1);
            List<ElectronicFenceFile> tmplist = new ArrayList<>();
            tmplist.add(newitem1);
            outfence.setFenceFileList(tmplist);
        } while (false);
        return outfence;
    }

    @Override
    public R<List<AddElectroincFenceListDto>> SaveFenceList(List<AddElectroincFenceListDto> addfences, LoginUser loginUser) {
        List<AddElectroincFenceListDto> resFencs = new ArrayList<>();
        do {
            //获取政府下发的电子围栏
            List<ElectronicFence> fencelist = electronicFenceMapper.selectList(Wrappers.lambdaQuery(ElectronicFence.class)
                    .in(ElectronicFence::getFenceType, 102));
            if (fencelist.isEmpty()) {
                for (AddElectroincFenceListDto fence : addfences) {
                    fence.setFenceChkType("101");
                    resFencs.add(fence);
                }
                break;
            }
            List<Polygon> empPoints = new ArrayList<>();
            for (ElectronicFence item : fencelist) {
                List<ElectronicFenceFile> list = fenceFileMapper.selectList(Wrappers.lambdaQuery(ElectronicFenceFile.class)
                        .in(ElectronicFenceFile::getFenceCode, item.getFenceCode()));
                if (list.isEmpty()) continue;
                for (ElectronicFenceFile item1 : list) {
                    List<List<CaPoint>> geolists1 = GeoHelper.parseFenceData(item1.getFenceAreaPoint(), "");
                    if (geolists1.isEmpty()) continue;
                    Polygon polygon2 = ConvexHull.CreatePolygon(geolists1.get(0));
                    empPoints.add(polygon2);
                }
            }
            if (empPoints.isEmpty()) break;
            for (AddElectroincFenceListDto fence : addfences) {
                List<List<CaPoint>> geolists = GeoHelper.parseFenceData(fence.getFenceAreaPoint(), "");
                if (geolists.isEmpty()) {
                    fence.setFenceChkType("101");
                    continue;
                }
                List<CaPoint> inPoints = geolists.get(0);
                if (inPoints.isEmpty()) {
                    fence.setFenceChkType("101");
                    continue;
                }
                Polygon polygon2 = ConvexHull.CreatePolygon(inPoints);
                if (CheckFenceData(empPoints, polygon2)) {
                    double length = ConvexHull.longestDistance(inPoints);
                    double areamet = ConvexHull.planarPolygonAreaMeters(inPoints);
                    fence.setMileage(BigDecimal.valueOf(length));
                    fence.setFenceArea(BigDecimal.valueOf(areamet / 10));
                    fence.setFenceChkType("102");
                    //保存到围栏表
                    // InsertFenceTable(fence,loginUser);
                } else {
                    fence.setFenceChkType("101");
                }
            }
            for (AddElectroincFenceListDto fence : addfences) {
                resFencs.add(fence);
            }
        } while (false);
        return R.success(resFencs);
    }

    @Override
    public R<Void> submitFlow(Long fenceId, LoginUser loginUser) {
        log.debug("将围栏数据提交到工作流:{}", fenceId);
        ElectronicFence electronicFence = electronicFenceMapper.selectById(fenceId);
        if (electronicFence == null) {
            return R.error("没有查询到围栏数据");
        }
//        if (!electronicFence.getStatus().equals(ElectronicFenceStatusEnum.DRAFT.getStatus())) {
//            return R.error("围栏数据不是[未初始化]状态,无法提交");
//        }
        SubmitFlowReq submitFlowReq = new SubmitFlowReq();
        submitFlowReq.setBusinessType(FlowBusinessTypeEnum.ELECTRONIC_FENCE.getBusinessType());
        submitFlowReq.setBusinessId(fenceId.toString());
        submitFlowReq.setSubmitUserId(loginUser.getUserId());
        submitFlowReq.setProcessId(electronicFence.getFenceProcessId());
        log.debug("发起流程入参:{}", JSON.toJSONString(submitFlowReq));
        R<Long> longR = flowProcessClient.submitFlow(submitFlowReq);
        log.debug("发起流程出参:{}", JSON.toJSONString(longR));
        if (!longR.isSuccess()) {
            return R.error(longR.getMsg());
        }
        log.debug("发起流程成功,processId:{}", longR.getData());

//        //测试数据
//        ElectronicFence updateElectronicFence = new ElectronicFence();
//        updateElectronicFence.setId(electronicFence.getId());
//        updateElectronicFence.setFenceProcessId(-1L);
//        updateElectronicFence.setFenceProcessStatus(FlowProcessStatusEnum.COMPLETE.getStatus());
//        updateElectronicFence.setFenceStartTime(LocalDateTime.now());
//        updateElectronicFence.setStatus(ElectronicFenceStatusEnum.USABLE.getStatus());
//        electronicFenceMapper.updateById(updateElectronicFence);
//        electronicFencePush(electronicFence.getFenceCode());
        return R.success();
    }

    @Override
    public R<Void> approveNotify(ApproveNotifyReq approveNotifyReq) {
        log.debug("流程审批回调,approveNotifyReq:{}", JSON.toJSONString(approveNotifyReq));
        ElectronicFence electronicFence = electronicFenceMapper.selectById(Long.valueOf(approveNotifyReq.getBusinessId()));
        if (electronicFence == null) {
            throw new BusinessException("没有查询到业务id[" + approveNotifyReq.getBusinessId() + "]的数据");
        }
        ElectronicFence updateElectronicFence = new ElectronicFence();
        updateElectronicFence.setId(Long.valueOf(approveNotifyReq.getBusinessId()));
        updateElectronicFence.setUpdateTime(LocalDateTime.now());
        updateElectronicFence.setFenceProcessStatus(approveNotifyReq.getFenceProcessStatus());
        FlowProcessStatusEnum flowProcessStatusEnum = FlowProcessStatusEnum.getByStatus(approveNotifyReq.getFenceProcessStatus());
        if (flowProcessStatusEnum == null) {
            throw new BusinessException("无法识别流程状态[" + approveNotifyReq.getFenceProcessStatus() + "]");
        }
        switch (flowProcessStatusEnum) {
//            case APPROVAL: {//申请已提交
//                updateElectronicFence.setFenceProcessId(approveNotifyReq.getProcessId());
//                updateElectronicFence.setStatus(ElectronicFenceStatusEnum.APPROVAL.getStatus());
//                break;
//            }
//            case RETURN: {//申请驳回
//                updateElectronicFence.setStatus(ElectronicFenceStatusEnum.DRAFT.getStatus());
//                break;
//            }
            case COMPLETE: {//申请通过
                updateElectronicFence.setStatus(ElectronicFenceStatusEnum.USABLE.getStatus());
                updateElectronicFence.setFenceStartTime(LocalDateTime.now());
                break;
            }
            default: {
                throw new BusinessException("无法处理该流程状态");
            }
        }
        electronicFenceMapper.updateById(updateElectronicFence);
        try {
            //将围栏数据发送到政府端
//            if (flowProcessStatusEnum == FlowProcessStatusEnum.COMPLETE) {
//                electronicFencePush(electronicFence.getFenceCode());
//            }
            electronicFencePush(electronicFence.getFenceCode());
        } catch (RuntimeException e) {
            log.error("将围栏数据发送到政府端报错:", e);
        }
        return R.success();
    }

    @Override
    public Map<String, ElectronicFence> queryElectronicFenceByFenceCode(Set<String> fenceCodeSet) {
        if (CollectionUtils.isEmpty(fenceCodeSet)) {
            return new HashMap<>();
        }
        List<ElectronicFence> electronicFences = electronicFenceMapper.selectList(Wrappers.lambdaQuery(ElectronicFence.class)
                .in(ElectronicFence::getFenceCode, fenceCodeSet));
        Map<String, ElectronicFence> collect = electronicFences.stream().collect(Collectors.toMap(ElectronicFence::getFenceCode, t -> t, (t1, t2) -> t1));
        return collect;
    }

    @Override
    public Integer queryEffectiveFenceCount(List<String> areaCodeList) {
        return SqlHelper.retCount(electronicFenceMapper.selectCount(Wrappers.lambdaQuery(ElectronicFence.class)
                .in(CollectionUtils.isNotEmpty(areaCodeList), ElectronicFence::getFenceCityCode, areaCodeList)));
    }

    /**
     * 构建围栏表查询参数
     *
     * @param queryElectronicFenceDto
     * @return
     */
    private LambdaQueryWrapper<ElectronicFence> getQW(QueryElectronicFenceDto queryElectronicFenceDto) {
        if (queryElectronicFenceDto == null) {
            queryElectronicFenceDto = new QueryElectronicFenceDto();
        }
        return Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getCode())
                .eq(queryElectronicFenceDto.getId() != null, ElectronicFence::getId, queryElectronicFenceDto.getId())
                .like(StringUtils.isNotBlank(queryElectronicFenceDto.getFenceCode()), ElectronicFence::getFenceCode, queryElectronicFenceDto.getFenceCode())
                .eq(StringUtils.isNotBlank(queryElectronicFenceDto.getFenceCityCode()), ElectronicFence::getFenceCityCode, queryElectronicFenceDto.getFenceCityCode())
                .in(CollectionUtils.isNotEmpty(queryElectronicFenceDto.getCityCodeSet()), ElectronicFence::getFenceCityCode, queryElectronicFenceDto.getCityCodeSet())
                .eq(StringUtils.isNotBlank(queryElectronicFenceDto.getFenceName()), ElectronicFence::getFenceName, queryElectronicFenceDto.getFenceName())
                .eq(queryElectronicFenceDto.getFenceType() != null, ElectronicFence::getFenceType, queryElectronicFenceDto.getFenceType())
                .eq(StringUtils.isNotBlank(queryElectronicFenceDto.getFenceType1()), ElectronicFence::getFenceType1, queryElectronicFenceDto.getFenceType1())
                .eq(StringUtils.isNotBlank(queryElectronicFenceDto.getFenceProcessStatus()), ElectronicFence::getFenceProcessStatus, queryElectronicFenceDto.getFenceProcessStatus())
                .ge(queryElectronicFenceDto.getCreateTimeStart() != null, ElectronicFence::getCreateTime, queryElectronicFenceDto.getCreateTimeStart())
                .le(queryElectronicFenceDto.getCreateTimeEnd() != null, ElectronicFence::getCreateTime, queryElectronicFenceDto.getCreateTimeEnd())
                .eq(queryElectronicFenceDto.getUsableFlag() != null, ElectronicFence::getUsableFlag, queryElectronicFenceDto.getUsableFlag())
                .orderByDesc(ElectronicFence::getId);
    }

    /**
     * 将企业端数据发送到政府端
     *
     * @param FenceCode
     */
    @Override
    public void electronicFencePush(String FenceCode) {
        ElectronicFence fence = detailsByFenceCode(FenceCode);
        ElectronicFencePushReq electronicFencePushReq = new ElectronicFencePushReq();
        BeanUtils.copyProperties(fence, electronicFencePushReq);
        List<ElectronicFenceFilePushReq> collect = fence.getFenceFileList().stream().map(electronicFenceFile -> {
            ElectronicFenceFilePushReq electronicFenceFilePushRes = new ElectronicFenceFilePushReq();
            BeanUtils.copyProperties(electronicFenceFile, electronicFenceFilePushRes);
            return electronicFenceFilePushRes;
        }).collect(Collectors.toList());
        electronicFencePushReq.setFenceFileList(collect);
        log.debug("将围栏数据发送到政府端请求:{}", JSON.toJSONString(electronicFencePushReq));
        R<Void> electronicFencePushResR = electronicFenceClient.electronicFencePush(electronicFencePushReq);
        log.debug("将围栏数据发送到政府端响应:{}", JSON.toJSONString(electronicFencePushResR));
        if (!electronicFencePushResR.isSuccess()) {
            log.debug("发送失败");
        } else {
            log.debug("发送成功");
        }
    }

    @Override
    public ElectronicFence selectByFenceCode(String fenceCode) {
        return electronicFenceMapper.selectOne(Wrappers.<ElectronicFence>lambdaQuery().eq(ElectronicFence::getFenceCode, fenceCode).last("limit 1"));
    }

    /**
     * 多类型查询电子围栏列表
     *
     * @param queryQueryFenceVo
     * @return
     */
    public List<ReqFenceTreeVo> fenceTreeDataList(QueryFenceVo queryQueryFenceVo) {
        return electronicFenceMapper.fenceTreeDataList(queryQueryFenceVo.getFenceType(),
                queryQueryFenceVo.getFenceType1(),
                queryQueryFenceVo.getFenceType2(),
                queryQueryFenceVo.getFenceType3()
        );
    }

    private List<ElectronicFence> GetFenceTypeDataList(String areaCode) {
        Set<String> areaList = baseAreaService.getAllByAreaCode(areaCode).stream().map(BaseArea::getAreaCode).collect(Collectors.toSet());
        if (areaList.isEmpty()) {
            return null;
        }
        List<ElectronicFence> fencelist = electronicFenceMapper.selectFenceListForEares(areaList);
        if (fencelist.isEmpty()) {
            return null;
        }
        return fencelist;
    }

    /**
     * 多类型查询电子围栏所有列表
     */
    public List<ReqFenceTreeAllVo> fenceTreeAllDataList(String[] earecodes) {
        List<ReqFenceTreeAllVo> result = new ArrayList<>();
        List<ElectronicFence> resFenceData = new ArrayList<>();

        // 1. 获取所有可用围栏数据
        for (String eare : earecodes) {
            List<ElectronicFence> tempList = GetFenceTypeDataList(eare);
            if (tempList != null && !tempList.isEmpty()) {
                List<ElectronicFence> filteredList = tempList.stream()
                        .filter(fence -> fence.getUsableFlag() != null && !Objects.equals(fence.getUsableFlag(), 0))
                        .collect(Collectors.toList());
                resFenceData.addAll(filteredList);
            }
        }

        if (resFenceData.isEmpty()) {
            return new ArrayList<>();
        }

        // 2. 获取所有围栏的文件数据
        Map<String, List<ElectronicFenceFile>> fenceFilesMap = new HashMap<>();
        Set<String> fenceCodeSet = resFenceData.stream()
                .map(ElectronicFence::getFenceCode)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toSet());

        if (!fenceCodeSet.isEmpty()) {
            // 查询所有围栏对应的文件数据
            List<ElectronicFenceFile> allFenceFiles = fenceFileMapper.selectList(
                    Wrappers.lambdaQuery(ElectronicFenceFile.class)
                            .in(ElectronicFenceFile::getFenceCode, fenceCodeSet)
                            .orderByAsc(ElectronicFenceFile::getId)
            );

            // 按 fenceCode 分组
            fenceFilesMap = allFenceFiles.stream()
                    .filter(file -> StringUtils.isNotBlank(file.getFenceAreaPoint()))
                    .collect(Collectors.groupingBy(ElectronicFenceFile::getFenceCode));
        }

        // 3. 构建类型树
        List<FenceAreaItem> eareTree = electronicFenceMapper.selectfenceTree(null);
        if (CollectionUtils.isEmpty(eareTree)) {
            return new ArrayList<>();
        }

        // 4. 获取第一层类型
        List<FenceAreaItem> firstLevelTypes = eareTree.stream()
                .filter(item -> item.getLevel() != null && item.getLevel().equals(1))
                .collect(Collectors.toList());

        if (firstLevelTypes.isEmpty()) {
            return new ArrayList<>();
        }

        // 5. 构建返回结果
        for (FenceAreaItem typeItem : firstLevelTypes) {
            ReqFenceTreeAllVo typeNode = new ReqFenceTreeAllVo();
            typeNode.setFencetype(typeItem.getCode());
            typeNode.setFencetypeName(getFenceTypeName(typeItem.getCode()));

            // 获取该类型下的所有围栏数据
            List<ReqFenceTreeAllVo> children = new ArrayList<>();
            for (ElectronicFence fence : resFenceData) {
                if (isFenceMatchType(fence, typeItem.getCode())) {
                    ReqFenceTreeAllVo fenceVo = convertToVo(fence);

                    // 设置 fenceData
                    String fenceData = getFenceData(fence.getFenceCode(), fenceFilesMap);
                    fenceVo.setFenceData(fenceData);

                    children.add(fenceVo);
                }
            }

            typeNode.setChildren(children);
            result.add(typeNode);
        }
        return result;
    }

    /**
     * 根据 fenceCode 获取拼接后的 fenceData
     *
     * @param fenceCode     围栏编码
     * @param fenceFilesMap 围栏文件映射
     * @return 二维数组字符串形式的 fenceData，没有数据时返回 null
     */
    private String getFenceData(String fenceCode, Map<String, List<ElectronicFenceFile>> fenceFilesMap) {
        if (StringUtils.isBlank(fenceCode) || fenceFilesMap == null || !fenceFilesMap.containsKey(fenceCode)) {
            return null;
        }

        List<ElectronicFenceFile> files = fenceFilesMap.get(fenceCode);
        if (CollectionUtils.isEmpty(files)) {
            return null;
        }

        // 过滤掉空字符串
        List<ElectronicFenceFile> validFiles = files.stream()
                .filter(file -> StringUtils.isNotBlank(file.getFenceAreaPoint()))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(validFiles)) {
            return null;
        }

        // 拼接所有 fence_area_point 为二维数组
        List<String> pointArrays = new ArrayList<>();
        for (ElectronicFenceFile file : validFiles) {
            // fence_area_point 已经是 JSON 数组字符串，直接添加
            pointArrays.add(file.getFenceAreaPoint());
        }

        if (CollectionUtils.isEmpty(pointArrays)) {
            return null;
        }

        // 将多个一维数组组合成二维数组
        return "[" + String.join(",", pointArrays) + "]";
    }


    /**
     * 根据类型名称获取显示名称
     */
    private String getFenceTypeName(String typeCode) {
        switch (typeCode) {
            case "101":
                return "政府下发围栏";
            case "102":
                return "自建围栏";
            default:
                return "其他围栏";
        }
    }

    /**
     * 根据类型查找对应的围栏数据
     */
    private List<ReqFenceTreeAllVo> findFencesByType(List<ElectronicFence> fenceList, String typeCode) {
        return fenceList.stream()
                .filter(fence -> isFenceMatchType(fence, typeCode))
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    /**
     * 判断围栏是否匹配指定类型
     */
    private boolean isFenceMatchType(ElectronicFence fence, String typeCode) {
        if (fence.getFenceType() == null) {
            return false;
        }

        String fenceTypeStr = fence.getFenceType().toString();
        return typeCode.equals(fenceTypeStr);
    }


    /**
     * 将 ElectronicFence 转换为 ReqFenceTreeAllVo
     */
    private ReqFenceTreeAllVo convertToVo(ElectronicFence fence) {
        ReqFenceTreeAllVo vo = new ReqFenceTreeAllVo();
        vo.setFenceid(fence.getId());
        vo.setFenceCode(fence.getFenceCode());
        vo.setFenceName(fence.getFenceName());
        vo.setEareCode(fence.getFenceCityCode());
        vo.setEareName(fence.getFenceCityName());
        vo.setFencetype(fence.getFenceType() != null ? fence.getFenceType().toString() : null);
        vo.setFencetype1(fence.getFenceType1() != null ? fence.getFenceType1() : null);
        vo.setFencetypeName(getFenceTypeName(fence.getFenceType() != null ? fence.getFenceType().toString() : null));
        return vo;
    }


    private List<ElectronicFenceFile> fileConvertPoint(List<ElectronicFenceFile> fileList) {
        Map<Boolean, List<ElectronicFenceFile>> collect = fileList.stream().collect(Collectors.partitioningBy(e -> StringUtils.isNotBlank(e.getFenceFileAddr()) && StringUtils.isBlank(e.getFenceAreaPoint())));
        if (!collect.containsKey(true)) {
            return fileList;
        }
        List<ElectronicFenceFile> electronicFenceFileList = new ArrayList<>();
        collect.get(true).forEach(electronicFenceFile -> {
            List<List<CaPoint>> lists = GeoHelper.parseFenceData(electronicFenceFile.getFenceAreaPoint(), electronicFenceFile.getFenceFileAddr());
            lists.forEach(list -> {
                ElectronicFenceFile file = new ElectronicFenceFile();
                BeanUtils.copyProperties(electronicFenceFile, file);
                file.setFenceAreaPoint(JSON.toJSONString(list));
                electronicFenceFileList.add(file);
            });
        });
        if (collect.containsKey(false)) {
            electronicFenceFileList.addAll(collect.get(false));
        }
        return electronicFenceFileList.stream().filter(Objects::nonNull).collect(Collectors.toList());
    }

    public String GetFixHost(String oldHost) {
        String fileAddr = oldHost;
        do {
            int index = fileAddr.indexOf("113.204.205.26");
            if (-1 != index) {
                fileAddr = fileAddr.replace("113.204.205.26", "192.168.2.2");
            }
        } while (false);
        return fileAddr;
    }

    private List<Polygon> GetGovFenceList() {
        List<Polygon> reslist = new ArrayList<>();
        do {
            List<ElectronicFence> govlist = electronicFenceMapper.selectList(Wrappers.lambdaQuery(ElectronicFence.class)
                    .eq(ElectronicFence::getFenceType, Integer.valueOf(FenceTypeEnum.GOVWL.getCode())));
            if (govlist == null || govlist.isEmpty()) break;
            for (ElectronicFence item : govlist) {
                List<ElectronicFenceFile> geolist = fenceFileMapper.selectList(Wrappers.lambdaQuery(ElectronicFenceFile.class)
                        .eq(null != item.getFenceCode(), ElectronicFenceFile::getFenceCode, item.getFenceCode()));
                if (null == geolist || geolist.isEmpty()) continue;
                for (ElectronicFenceFile item1 : geolist) {
                    List<CaPoint> points1 = GeoHelper.parseFenceData(item1.getFenceAreaPoint());
                    if (null == points1 || points1.isEmpty()) continue;
                    points1.add(points1.get(0));
                    Polygon polygon = ConvexHull.CreatePolygon(points1);
                    if (null == polygon) continue;
                    reslist.add(polygon);
                }
            }
        } while (false);
        return reslist;
    }

    public boolean CheckFenceData(String geodata) {
        boolean restate = false;
        do {
            if (null == geodata || geodata.isEmpty()) break;
            List<List<CaPoint>> reslist = GeoHelper.parseFenceData(geodata, null);
            if (null == reslist || reslist.isEmpty()) break;
            List<CaPoint> points = reslist.get(0);
            if (null == points || points.isEmpty()) break;
            points.add(points.get(0));
            Polygon curPolygon = ConvexHull.CreatePolygon(points);
            if (null == curPolygon) break;
            List<Polygon> tmplist = GetGovFenceList();
            if (null == tmplist || tmplist.isEmpty()) break;
            double cureare = ConvexHull.planarPolygonAreaMeters(points);
            if (cureare <= 0.00001) break;
            for (Polygon polygon : tmplist) {
                double xjeare = ConvexHull.getInterArea(polygon, curPolygon);
                if (xjeare <= 0.00001) continue;
                if (!(xjeare / cureare * 100 > 0.5)) continue;
                restate = true;
                break;
            }
        } while (false);
        return restate;
    }

    public boolean CheckFenceDataNew(String geodata) {
        boolean restate = false;
        do {
            if (StringUtils.isBlank(geodata)) break;

            // 1. 解析geodata为多边形环列表
            List<List<CaPoint>> reslist = parsePolygonRings(convertPolygonToJson(geodata));
            if (CollectionUtils.isEmpty(reslist)) break;

            // 2. 处理多环情况（外环+内环）
            // 如果只有一个环，按外环处理
            if (reslist.size() == 1) {
                List<CaPoint> outerRing = reslist.get(0);
                if (CollectionUtils.isEmpty(outerRing)) break;

                // 创建多边形（需要闭合多边形）
                List<CaPoint> closedPoints = new ArrayList<>(outerRing);
                // 确保多边形闭合
                if (!closedPoints.isEmpty() && !closedPoints.get(0).equals(closedPoints.get(closedPoints.size() - 1))) {
                    closedPoints.add(closedPoints.get(0));
                }

                Polygon curPolygon = ConvexHull.CreatePolygon(closedPoints);

                // 计算外环面积（总面积）
                double outerArea = ConvexHull.planarPolygonAreaMeters(closedPoints);
                if (outerArea <= 0.00001) break;

                // 获取政府围栏列表进行比较
                List<Polygon> tmplist = GetGovFenceList();
                if (CollectionUtils.isEmpty(tmplist)) break;

                for (Polygon polygon : tmplist) {
                    double intersectionArea = ConvexHull.getInterArea(polygon, curPolygon);
                    if (intersectionArea <= 0.00001) continue;

                    // 判断重叠比例是否超过50%
                    if ((intersectionArea / outerArea * 100) > 0.5) {
                        restate = true;
                        break;
                    }
                }
            } else {
                // 3. 处理多环情况（有内外环）
                // 第一个环是外环，后续环是内环
                List<CaPoint> outerRing = reslist.get(0);
                if (CollectionUtils.isEmpty(outerRing)) break;

                // 创建外环多边形
                List<CaPoint> closedOuterPoints = new ArrayList<>(outerRing);
                if (!closedOuterPoints.isEmpty() && !closedOuterPoints.get(0).equals(closedOuterPoints.get(closedOuterPoints.size() - 1))) {
                    closedOuterPoints.add(closedOuterPoints.get(0));
                }

                Polygon outerPolygon = ConvexHull.CreatePolygon(closedOuterPoints);

                // 计算外环面积
                double outerArea = ConvexHull.planarPolygonAreaMeters(closedOuterPoints);
                if (outerArea <= 0.00001) break;

                // 创建内环多边形列表
                List<Polygon> innerPolygons = new ArrayList<>();
                for (int i = 1; i < reslist.size(); i++) {
                    List<CaPoint> innerRing = reslist.get(i);
                    if (CollectionUtils.isNotEmpty(innerRing)) {
                        List<CaPoint> closedInnerPoints = new ArrayList<>(innerRing);
                        if (!closedInnerPoints.isEmpty() && !closedInnerPoints.get(0).equals(closedInnerPoints.get(closedInnerPoints.size() - 1))) {
                            closedInnerPoints.add(closedInnerPoints.get(0));
                        }

                        Polygon innerPolygon = ConvexHull.CreatePolygon(closedInnerPoints);
                        innerPolygons.add(innerPolygon);
                    }
                }

                // 获取政府围栏列表
                List<Polygon> govFences = GetGovFenceList();
                if (CollectionUtils.isEmpty(govFences)) break;

                for (Polygon govPolygon : govFences) {
                    // 计算外环与政府围栏的交集面积
                    double outerIntersectionArea = ConvexHull.getInterArea(govPolygon, outerPolygon);
                    if (outerIntersectionArea <= 0.00001) continue;

                    // 减去内环与政府围栏的交集面积（如果有内环）
                    double totalIntersectionArea = outerIntersectionArea;
                    for (Polygon innerPolygon : innerPolygons) {
                        double innerIntersectionArea = ConvexHull.getInterArea(govPolygon, innerPolygon);
                        totalIntersectionArea -= innerIntersectionArea;
                    }

                    // 确保交集面积不为负
                    totalIntersectionArea = Math.max(0, totalIntersectionArea);

                    // 判断重叠比例是否超过50%
                    if ((totalIntersectionArea / outerArea * 100) > 0.5) {
                        restate = true;
                        break;
                    }
                }
            }
        } while (false);

        return restate;
    }

    public boolean CheckFenceDataNew1(String geodata) {
        boolean restate = false;
        do {
            if (StringUtils.isBlank(geodata)) break;

            // 1. 解析geodata为多边形环列表
            List<List<CaPoint>> reslist = parsePolygonRings(geodata);
            if (CollectionUtils.isEmpty(reslist)) break;

            // 2. 处理多环情况（外环+内环）
            // 如果只有一个环，按外环处理
            if (reslist.size() == 1) {
                List<CaPoint> outerRing = reslist.get(0);
                if (CollectionUtils.isEmpty(outerRing)) break;

                // 创建多边形（需要闭合多边形）
                List<CaPoint> closedPoints = new ArrayList<>(outerRing);
                // 确保多边形闭合
                if (!closedPoints.isEmpty() && !closedPoints.get(0).equals(closedPoints.get(closedPoints.size() - 1))) {
                    closedPoints.add(closedPoints.get(0));
                }

                Polygon curPolygon = ConvexHull.CreatePolygon(closedPoints);

                // 计算外环面积（总面积）
                double outerArea = ConvexHull.planarPolygonAreaMeters(closedPoints);
                if (outerArea <= 0.00001) break;

                // 获取政府围栏列表进行比较
                List<Polygon> tmplist = GetGovFenceList();
                if (CollectionUtils.isEmpty(tmplist)) break;

                for (Polygon polygon : tmplist) {
                    double intersectionArea = ConvexHull.getInterArea(polygon, curPolygon);
                    if (intersectionArea <= 0.00001) continue;

                    // 判断重叠比例是否超过50%
                    if ((intersectionArea / outerArea * 100) > 0.5) {
                        restate = true;
                        break;
                    }
                }
            } else {
                // 3. 处理多环情况（有内外环）
                // 第一个环是外环，后续环是内环
                List<CaPoint> outerRing = reslist.get(0);
                if (CollectionUtils.isEmpty(outerRing)) break;

                // 创建外环多边形
                List<CaPoint> closedOuterPoints = new ArrayList<>(outerRing);
                if (!closedOuterPoints.isEmpty() && !closedOuterPoints.get(0).equals(closedOuterPoints.get(closedOuterPoints.size() - 1))) {
                    closedOuterPoints.add(closedOuterPoints.get(0));
                }

                Polygon outerPolygon = ConvexHull.CreatePolygon(closedOuterPoints);

                // 计算外环面积
                double outerArea = ConvexHull.planarPolygonAreaMeters(closedOuterPoints);
                if (outerArea <= 0.00001) break;

                // 创建内环多边形列表
                List<Polygon> innerPolygons = new ArrayList<>();
                for (int i = 1; i < reslist.size(); i++) {
                    List<CaPoint> innerRing = reslist.get(i);
                    if (CollectionUtils.isNotEmpty(innerRing)) {
                        List<CaPoint> closedInnerPoints = new ArrayList<>(innerRing);
                        if (!closedInnerPoints.isEmpty() && !closedInnerPoints.get(0).equals(closedInnerPoints.get(closedInnerPoints.size() - 1))) {
                            closedInnerPoints.add(closedInnerPoints.get(0));
                        }

                        Polygon innerPolygon = ConvexHull.CreatePolygon(closedInnerPoints);
                        innerPolygons.add(innerPolygon);
                    }
                }

                // 获取政府围栏列表
                List<Polygon> govFences = GetGovFenceList();
                if (CollectionUtils.isEmpty(govFences)) break;

                for (Polygon govPolygon : govFences) {
                    // 计算外环与政府围栏的交集面积
                    double outerIntersectionArea = ConvexHull.getInterArea(govPolygon, outerPolygon);
                    if (outerIntersectionArea <= 0.00001) continue;

                    // 减去内环与政府围栏的交集面积（如果有内环）
                    double totalIntersectionArea = outerIntersectionArea;
                    for (Polygon innerPolygon : innerPolygons) {
                        double innerIntersectionArea = ConvexHull.getInterArea(govPolygon, innerPolygon);
                        totalIntersectionArea -= innerIntersectionArea;
                    }

                    // 确保交集面积不为负
                    totalIntersectionArea = Math.max(0, totalIntersectionArea);

                    // 判断重叠比例是否超过50%
                    if ((totalIntersectionArea / outerArea * 100) > 0.5) {
                        restate = true;
                        break;
                    }
                }
            }
        } while (false);

        return restate;
    }


    @Override
    public R<List<InputTaskFenceDto>> inputFenceFile(String fencefile) {
        List<InputTaskFenceDto> reslist = new ArrayList<>();
        List<String> errorIds = new ArrayList<>(); // 记录geom为空的ID

        if (fencefile.isEmpty()) {
            return R.error("请上传正确的文件");
        }

        try {
            String strUrl = GetFixHost(fencefile);
            ObjectMapper objectMapper = new ObjectMapper();

            String jsonData = FileUtil.readString(new URL(strUrl), StandardCharsets.UTF_8);
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

            List<InputElectronicFenceFile> list = objectMapper.readValue(jsonData, new TypeReference<List<InputElectronicFenceFile>>() {
            });

            // 检查geom是否为空
            for (InputElectronicFenceFile item : list) {
                if (StringUtils.isBlank(item.getGeom())) {
                    errorIds.add(item.getId());
                }
            }

            // 如果有geom为空的记录，抛出异常
            if (!errorIds.isEmpty()) {
                String errorMessage = String.format("以下ID的geom字段为空: %s", String.join(", ", errorIds));
                return R.error(errorMessage);
            }

            // 处理正常数据
            for (InputElectronicFenceFile item : list) {
                int verifyStatus = 0;
                InputTaskFenceDto newItem = new InputTaskFenceDto();
                newItem.setFenceCode(item.getId());
                newItem.setEareName(Objects.isNull(item.getAreaName()) ? "重庆市两江新区" : item.getAreaName());
                newItem.setEareCode(Objects.isNull(item.getAreaCode()) ? "500300" : item.getAreaCode());
                newItem.setFenceType(FenceTypeEnum.MYSELWL.getIntCode());
                if (CheckFenceData(item.getGeom())) verifyStatus = 1;
                newItem.setVerifyStatus(verifyStatus);
                newItem.setFenceData(item.getGeom());
                //围栏使用状态
                newItem.setUseStatus(ElectronicFenceStatusEnum.NOT_USABLE.getIntCode());
                newItem.setStatus(Short.valueOf("1"));
                reslist.add(newItem);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return R.error("文件读取失败: " + e.getMessage());
        }

        return R.success(reslist);
    }


    /**
     * 批量插入或更新围栏数据（优化版）
     * 注意：建议在Service层加上 @Transactional 注解以保证数据一致性
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean inserDownGovFenceData(List<ElectronicFenceReq> list) {

        // 1. 参数校验
        if (list == null || list.isEmpty()) {
            return false;
        }

        // 用于记录是否有数据被处理（用于返回值）
        boolean hasProcessed = false;

        // 用于批量操作的集合
        List<ElectronicFence> updateList = new ArrayList<>();
        List<ElectronicFence> insertList = new ArrayList<>();
        List<ElectronicFenceFile> fileInsertList = new ArrayList<>();

        // 2. 第一步：遍历内存，分类数据（减少数据库交互）
        for (ElectronicFenceReq req : list) {
            // 查询围栏是否存在
            ElectronicFence dbFence = electronicFenceMapper.selectOne(
                    Wrappers.lambdaQuery(ElectronicFence.class)
                            .eq(ElectronicFence::getFenceCode, req.getFenceCode())
                            .last("LIMIT 1")
            );

            if (dbFence != null) {
                // 准备更新
                dbFence.setUpdateTime(LocalDateTime.now());
                BeanUtils.copyProperties(req, dbFence);
                updateList.add(dbFence);

                // 收集文件（先不插入，统一处理）
                processFenceFiles(req, fileInsertList);

            } else {
                // 准备新增
                ElectronicFence newFence = new ElectronicFence();
                newFence.setCreateTime(LocalDateTime.now());
                BeanUtils.copyProperties(req, newFence);
                insertList.add(newFence);

                // 收集文件
                processFenceFiles(req, fileInsertList);
            }
        }

        // 3. 第二步：执行数据库操作（批量处理）

        // 批量更新围栏
        if (!updateList.isEmpty()) {
            // 如果有更新，先删除旧文件（按 fenceCode 批量删除）
            List<String> updateCodes = updateList.stream()
                    .map(ElectronicFence::getFenceCode)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            fenceFileMapper.delete(Wrappers.lambdaQuery(ElectronicFenceFile.class)
                    .in(ElectronicFenceFile::getFenceCode, updateCodes));

            this.updateBatchById(updateList);
            hasProcessed = true;
        }

        // 批量新增围栏
        if (!insertList.isEmpty()) {
            // 或者使用循环插入（如果数据库不支持批量插入语法）
            insertList.forEach(electronicFenceMapper::insert);
            hasProcessed = true;
        }

        // 4. 第三步：批量插入文件（如果存在）
        if (!fileInsertList.isEmpty()) {
            // 这里可以优化：先按 fenceCode 分组删除（针对 insertList 的 fenceCode）
            List<String> insertCodes = insertList.stream()
                    .map(ElectronicFence::getFenceCode)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            if (!insertCodes.isEmpty()) {
                fenceFileMapper.delete(Wrappers.lambdaQuery(ElectronicFenceFile.class)
                        .in(ElectronicFenceFile::getFenceCode, insertCodes));
            }

            // 批量插入文件
            fileInsertList.forEach(fenceFileMapper::insert);
        }

        return hasProcessed;
    }

    // 提取公共方法：处理文件列表
    private void processFenceFiles(ElectronicFenceReq req, List<ElectronicFenceFile> targetList) {
        List<ElectronicFenceFileReq> files = req.getFenceFileList();
        if (files != null && !files.isEmpty()) {
            for (ElectronicFenceFileReq fileReq : files) {
                ElectronicFenceFile file = new ElectronicFenceFile();
                BeanUtils.copyProperties(fileReq, file);
                file.setFenceCode(req.getFenceCode());
                targetList.add(file);
            }
        }
    }
}




