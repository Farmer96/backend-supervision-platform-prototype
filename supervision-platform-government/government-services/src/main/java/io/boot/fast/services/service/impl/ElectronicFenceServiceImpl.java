package io.boot.fast.services.service.impl;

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
import io.boot.fast.api.company.model.req.AnnouncementNoticeReq;
import io.boot.fast.api.company.model.req.ElectronicFenceFileReq;
import io.boot.fast.api.company.model.req.ElectronicFenceReq;
import io.boot.fast.api.government.model.ElectronicFenceBody;
import io.boot.fast.api.government.model.req.AddTaskFenceReq;
import io.boot.fast.api.government.model.req.ElectronicFenceFilePushReq;
import io.boot.fast.api.government.model.req.ElectronicFencePushReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.domain.geo.ConvexHull;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.utils.FileConverterUtil;
import io.boot.fast.common.utils.MultiSplitWithClosureUtil;
import io.boot.fast.common.utils.ShpToListConverterUtil;
import io.boot.fast.common.utils.WktToPointsUtil;
import io.boot.fast.common.utils.file.FileUtils;
import io.boot.fast.common.utils.geoJson.GeoJSONParserUtil;
import io.boot.fast.dao.domain.dto.*;
import io.boot.fast.dao.domain.entity.BaseArea;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.ElectronicFence;
import io.boot.fast.dao.domain.entity.ElectronicFenceFile;
import io.boot.fast.dao.domain.vo.ElectronicFenceStatisticsVo;
import io.boot.fast.dao.domain.vo.FenceDataStatisticsVo;
import io.boot.fast.dao.domain.vo.FenceEnableProportionVo;
import io.boot.fast.dao.domain.vo.FenceProvinceAreaCountVo;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.boot.fast.dao.mapper.BaseAreaMapper;
import io.boot.fast.dao.mapper.ElectronicFenceFileMapper;
import io.boot.fast.dao.mapper.ElectronicFenceMapper;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.CompanyElectronicFenceClient;
import io.boot.fast.services.feign.client.NoticeCompanyClient;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.helper.GeoHelper;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.IElectronicFenceFileService;
import io.boot.fast.services.service.IElectronicFenceService;
import io.boot.fast.services.service.IFlowProcessService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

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
    private ElectronicFenceFileMapper electronicFenceFileMapper;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private IElectronicFenceFileService iElectronicFenceFileService;
    @Autowired
    private ICompanyInfoService iCompanyInfoService;
    @Autowired
    private IFlowProcessService iFlowProcessService;
    @Autowired
    private BaseAreaMapper baseAreaMapper;
    @Autowired
    private CompanyElectronicFenceClient companyElectronicFenceClient;
    @Autowired
    private NoticeCompanyClient noticeCompanyClient;

    // 使用静态ObjectMapper实例避免重复创建
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    static {
        OBJECT_MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @Override
    public List<ElectronicFence> selectList(QueryElectronicFenceDto queryElectronicFenceDto) {
        // 如果企业名称存在先模糊搜索企业信息
        if (StringUtils.isNotBlank(queryElectronicFenceDto.getApplicableCompany()) && StringUtils.isBlank(queryElectronicFenceDto.getCompanyName())) {
            queryElectronicFenceDto.setCompanyName(queryElectronicFenceDto.getApplicableCompany());
        }

        if (queryElectronicFenceDto.getFenceType() != null && queryElectronicFenceDto.getFenceType() == FenceTypeEnum.GOVWL.getIntCode()) {
            queryElectronicFenceDto.setCompanyId(null);
        }
        List<ElectronicFence> electronicFences = electronicFenceMapper.selectElectronicFenceList(queryElectronicFenceDto.getCompanyId(), queryElectronicFenceDto.getStatus(), getQW(queryElectronicFenceDto));
        Set<String> codeSet = electronicFences.stream().map(ElectronicFence::getFenceCode).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        Set<String> existCodeSet;
        Map<String, List<ElectronicFenceFile>> fileMap;
        if (CollectionUtils.isNotEmpty(codeSet)) {
            existCodeSet = electronicFenceMapper.queryUseFenceSet(queryElectronicFenceDto.getCompanyId(), codeSet);
            List<ElectronicFenceFile> list = iElectronicFenceFileService.list(Wrappers.lambdaQuery(ElectronicFenceFile.class)
                    .in(ElectronicFenceFile::getFenceCode, codeSet));
            List<ElectronicFenceFile> electronicFenceFiles = fileConvertPoint(list);
            fileMap = electronicFenceFiles.stream().collect(Collectors.groupingBy(ElectronicFenceFile::getFenceCode));
        } else {
            existCodeSet = new HashSet<>();
            fileMap = new HashMap<>();
        }
        Map<Long, CompanyInfo> companyMap = new HashMap<>();
        Map<String, CompanyInfo> companyCodeMap = new HashMap<>();
        if (queryElectronicFenceDto.getFenceType() != null && queryElectronicFenceDto.getFenceType() == FenceTypeEnum.MYSELWL.getIntCode()) {
            companyMap = iCompanyInfoService.getCompanyMap();
        } else {
            companyCodeMap = iCompanyInfoService.getCompanyCodeMap();
        }


        Map<Long, CompanyInfo> finalCompanyMap = companyMap;
        Map<String, CompanyInfo> finalCompanyCodeMap = companyCodeMap;
        electronicFences.forEach(electronicFence -> {
            if (existCodeSet.contains(electronicFence.getFenceCode())) {
                electronicFence.setStatus(ElectronicFenceStatusEnum.USABLE.getStatus());
            } else {
                electronicFence.setStatus(ElectronicFenceStatusEnum.NOT_USABLE.getStatus());
            }
            if (fileMap.containsKey(electronicFence.getFenceCode())) {
                electronicFence.setFenceFileList(fileMap.get(electronicFence.getFenceCode()));
            }
            if (electronicFence.getFenceType() == FenceTypeEnum.MYSELWL.getIntCode()) {
                if (finalCompanyMap.containsKey(electronicFence.getCompanyId())) {
                    CompanyInfo companyInfo = finalCompanyMap.get(electronicFence.getCompanyId());
                    electronicFence.setCompanyType(companyInfo.getCompanyType());
                    electronicFence.setCompanyName(companyInfo.getCompanyName());
                }
            } else {
                if (finalCompanyCodeMap.containsKey(electronicFence.getCompanyCodes())) {
                    CompanyInfo companyInfo = finalCompanyCodeMap.get(electronicFence.getCompanyCodes());
                    electronicFence.setCompanyType(companyInfo.getCompanyType());
                    electronicFence.setCompanyName(companyInfo.getCompanyName());
                }
            }

            if (electronicFence.getUsableFlag() == null) {
                electronicFence.setUsableFlag(1);
            }
        });
        return electronicFences;
    }

    @Override
    public R<FenceDataStatisticsVo> fenceStatistics(Long companyId, String areaCode, Integer fenceType) {
        //围栏状态字典
        Map<String, String> wlStatus1 = DictHelper.getDictMap("wl_status");
        Map<Integer, String> map = new HashMap<>();
        wlStatus1.entrySet().stream()
                .filter(wlStatus -> !StringUtils.equals("201", wlStatus.getKey()))
                .filter(wlStatus -> !StringUtils.equals("204", wlStatus.getKey())).forEach(item -> {
                    map.put(Integer.valueOf(item.getKey()), item.getValue());
                });
        FenceAreaCountDto fenceStatisticsByAreaCode = electronicFenceMapper.fenceStatisticsByAreaCode(companyId, areaCode, fenceType);
        FenceDataStatisticsVo fenceDataStatisticsVo = new FenceDataStatisticsVo();
        //围栏数量
        Integer fenceCount = fenceStatisticsByAreaCode.getFenceAreaCount();
        //围栏里程
        BigDecimal fenceMileage = fenceStatisticsByAreaCode.getFenceMileageSum();
        fenceDataStatisticsVo.setFenceMileageSum(fenceMileage);
        fenceDataStatisticsVo.setFenceAreaSum(fenceStatisticsByAreaCode.getFenceAreaSum());
        fenceDataStatisticsVo.setFenceCount(fenceCount);
        //使用的围栏数量
        Integer useFenceCount = electronicFenceMapper.useFenceCount(companyId, areaCode, fenceType);
        //未使用的围栏数量
        Integer notUseFenceCount = fenceCount - useFenceCount;
        if (notUseFenceCount < 0) {
            notUseFenceCount = 0;
        }
        List<FenceEnableProportionVo> fenceEnableProportionList = new ArrayList<>();
        Integer finalNotUseFenceCount = notUseFenceCount;
        map.entrySet().stream().forEach(wlStatus -> {
            FenceEnableProportionVo fenceEnableProportionVo = new FenceEnableProportionVo();
            fenceEnableProportionVo.setName(wlStatus.getValue());
            if (wlStatus.getKey().equals(202)) {
                fenceEnableProportionVo.setValue(useFenceCount);
            }
            if (wlStatus.getKey().equals(203)) {
                fenceEnableProportionVo.setValue(finalNotUseFenceCount);
            }
            fenceEnableProportionList.add(fenceEnableProportionVo);
        });
        fenceDataStatisticsVo.setFenceEnableProportionList(fenceEnableProportionList);
        return R.success(fenceDataStatisticsVo);
    }

    @Override
    public R<FenceProvinceAreaCountVo> fenceProvinceAreaCountList(Long companyId, String areaCode, Integer fenceType, LocalDateTime startTime, LocalDateTime endTime) {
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
        List<FenceAreaCountDto> areaCountDtoList = electronicFenceMapper.fenceProvinceAreaCountList(companyId, areaCode, fenceType, level, startTime, endTime);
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

    @Override
    public ElectronicFence detailsByFenceId(Long fenceId, LoginUser currentUser) {
        ElectronicFence electronicFence = electronicFenceMapper.selectById(fenceId);
        if (electronicFence == null) {
            return null;
        }
        ElectronicFenceFileDto electronicFenceFileDto = new ElectronicFenceFileDto();
        electronicFenceFileDto.setFenceCode(electronicFence.getFenceCode());
        List<ElectronicFenceFile> list = iElectronicFenceFileService.selectList(electronicFenceFileDto);
        List<ElectronicFenceFile> electronicFenceFiles = fileConvertPoint(list);
        electronicFence.setFenceFileList(electronicFenceFiles);
        if (electronicFence.getFenceProcessId() != null) {
            Set<Long> processIdSet = new HashSet<>(Arrays.asList(electronicFence.getFenceProcessId()));
            Map<Long, CurrentNodeVo> actionButtonMap = iFlowProcessService.queryActionButtonMap(processIdSet, currentUser);
            if (actionButtonMap.containsKey(electronicFence.getFenceProcessId())) {
                electronicFence.setCurrentNode(actionButtonMap.get(electronicFence.getFenceProcessId()));
            }
            String returnReason = iFlowProcessService.getReturnReason(electronicFence.getFenceProcessId());
            electronicFence.setReturnReason(returnReason);
        }
        Map<Long, CompanyInfo> companyMap = iCompanyInfoService.getCompanyMap();
        if (companyMap.containsKey(electronicFence.getCompanyId())) {
            CompanyInfo companyInfo = companyMap.get(electronicFence.getCompanyId());
            electronicFence.setCompanyType(companyInfo.getCompanyType());
            electronicFence.setCompanyName(companyInfo.getCompanyName());
        }
        return electronicFence;
    }

    @Override
    public ElectronicFence detailsByFenceCode(Long companyId, String fenceCode) {
        ElectronicFence electronicFence = electronicFenceMapper.selectOne(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getFenceCode, fenceCode)
                .eq(ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .eq(companyId != null, ElectronicFence::getCompanyId, companyId)
                .last("limit 1"));
        if (electronicFence != null) {
            ElectronicFenceFileDto electronicFenceFileDto = new ElectronicFenceFileDto();
            electronicFenceFileDto.setFenceCode(electronicFence.getFenceCode());
            electronicFenceFileDto.setCompanyId(companyId);
            List<ElectronicFenceFile> list = iElectronicFenceFileService.selectList(electronicFenceFileDto);
            electronicFence.setFenceFileList(list);
        }
        boolean existFlag = false;
        if (electronicFence != null && StringUtils.isNotEmpty(electronicFence.getFenceCode())) {
            Set<String> existCodeSet = electronicFenceMapper.queryUseFenceSet(companyId, new HashSet<>(Collections.singletonList(electronicFence.getFenceCode())));
            if (existCodeSet.contains(electronicFence.getFenceCode())) {
                existFlag = true;
            }
        }
        if (existFlag) {
            electronicFence.setStatus(ElectronicFenceStatusEnum.USABLE.getStatus());
        } else {
            if (electronicFence != null) {
                electronicFence.setStatus(ElectronicFenceStatusEnum.NOT_USABLE.getStatus());
            }
        }
        return electronicFence;
    }

    @Override
    public R<Void> electronicFencePush(ElectronicFencePushReq electronicFencePushReq) {
        log.debug("更新和保存围栏数据,electronicFencePushReq:{}", JSON.toJSONString(electronicFencePushReq));
        ElectronicFence electronicFence = electronicFenceMapper.selectOne(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getFenceCode, electronicFencePushReq.getFenceCode())
                .eq(ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .last("limit 1"));
        if (electronicFence != null) {
            //更新围栏表数据
            ElectronicFence updateElectronicFence = new ElectronicFence();
            BeanUtils.copyProperties(electronicFencePushReq, updateElectronicFence);
            updateElectronicFence.setUpdateTime(LocalDateTime.now());
            updateElectronicFence.setId(electronicFence.getId());
            transactionTemplate.executeWithoutResult(status -> {
                electronicFenceMapper.updateById(updateElectronicFence);
                iElectronicFenceFileService.insertAndUpdate(electronicFencePushReq.getFenceCode(), electronicFencePushReq.getCompanyId(), electronicFencePushReq.getFenceFileList());
            });
        } else {
            //新增围栏表数据
            ElectronicFence addElectronicFence = new ElectronicFence();
            BeanUtils.copyProperties(electronicFencePushReq, addElectronicFence);
            addElectronicFence.setFenceProcessStatus(null);
            addElectronicFence.setCreateTime(LocalDateTime.now());
            transactionTemplate.executeWithoutResult(status -> {
                electronicFenceMapper.insert(addElectronicFence);
                iElectronicFenceFileService.insertAndUpdate(electronicFencePushReq.getFenceCode(), electronicFencePushReq.getCompanyId(), electronicFencePushReq.getFenceFileList());
                // 同步企业端
                List<ElectronicFenceFile> fenceFileList = new ArrayList<>();
                List<ElectronicFence> electronicFenceList = new ArrayList<>();
                for (ElectronicFenceFilePushReq filePushReq :electronicFencePushReq.getFenceFileList()){
                    ElectronicFenceFile fenceFile = new ElectronicFenceFile();
                    BeanUtils.copyProperties(filePushReq, fenceFile);
                    fenceFileList.add(fenceFile);
                }
                addElectronicFence.setFenceFileList(fenceFileList);
                electronicFenceList.add(addElectronicFence);
                syncEnterpriseData(electronicFenceList);
            });
        }

        return R.success();
    }

    @Override
    public R<Void> electronicFenceUpdates(List<ElectronicFence> electronicFenceList) {
        // 1. 判空校验
        if (CollectionUtils.isEmpty(electronicFenceList)) {
            return R.error("围栏数据为空");
        }

        // 2. 使用事务模板，整个批次在一个事务中处理（或根据业务拆分为小批次）
        transactionTemplate.executeWithoutResult(status -> {
            try {
                // 2.1 批量设置状态
                electronicFenceList.forEach(fence ->
                        fence.setIsDel(DeleteStatus.ACTIVE.getCode())
                );

                // 3. 批量更新围栏主表
                this.updateBatchById(electronicFenceList);

                // 4. 收集所有 fenceFileList，批量更新
                List<ElectronicFenceFile> allFenceFiles = new ArrayList<>();
                for (ElectronicFence fence : electronicFenceList) {
                    List<ElectronicFenceFile> fileList = fence.getFenceFileList();
                    if (CollectionUtils.isNotEmpty(fileList)) {
                        allFenceFiles.addAll(fileList);
                    }
                }

                // 5. 批量更新附件表（非空才执行）
                if (CollectionUtils.isNotEmpty(allFenceFiles)) {
                    iElectronicFenceFileService.updateBatchById(allFenceFiles);
                }

            } catch (Exception e) {
                // 事务回滚
                status.setRollbackOnly();
                log.error("电子围栏批量更新失败", e);
                throw e;
            }
        });

        // 6. 同步到企业端（可在事务外异步执行，避免影响主流程）
        syncEnterpriseData(electronicFenceList);

        return R.success();
    }

    @Override
    public Map<String, Long> getFenceIdByFenceCode(Long companyId, Set<String> fenceCodeSet) {
        if (CollectionUtils.isEmpty(fenceCodeSet)) {
            return new HashMap<>();
        }
        List<ElectronicFence> electronicFences = electronicFenceMapper.selectList(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getCompanyId, companyId)
                .eq(ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .in(ElectronicFence::getFenceCode, fenceCodeSet)
                .select(ElectronicFence::getId, ElectronicFence::getFenceCode));
        Map<String, Long> collect = electronicFences.stream().collect(Collectors.toMap(ElectronicFence::getFenceCode, ElectronicFence::getId, (t1, t2) -> t1));
        return collect;
    }

    @Override
    public List<ElectronicFenceStatisticsVo> queryFenceCompanyList(QueryCompanyInfoDto queryCompanyInfoDto) {
        List<CompanyInfo> list = iCompanyInfoService.queryCompanyList(queryCompanyInfoDto);
        List<ElectronicFenceStatisticsVo> collect = list.stream().map(companyInfo -> {
            ElectronicFenceStatisticsVo fenceStatisticsVo = electronicFenceStatistics(companyInfo.getId(), FenceTypeEnum.MYSELWL.getIntCode());
            fenceStatisticsVo.setCompanyId(companyInfo.getId());
            fenceStatisticsVo.setCompanyName(companyInfo.getCompanyName());
            fenceStatisticsVo.setCompanyType(companyInfo.getCompanyType());
            return fenceStatisticsVo;
        }).collect(Collectors.toList());
        return collect;
    }

    @Override
    public Integer queryEffectiveFenceCount(Long companyId, Integer fenceType) {
        return SqlHelper.retCount(electronicFenceMapper.selectCount(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(companyId != null, ElectronicFence::getCompanyId, companyId)
                .eq( ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .eq(fenceType != null, ElectronicFence::getFenceType, fenceType)));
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
        LambdaQueryWrapper<ElectronicFence> lambdaQueryWrapper = Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(queryElectronicFenceDto.getId() != null, ElectronicFence::getId, queryElectronicFenceDto.getId())
                .eq(ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .eq(queryElectronicFenceDto.getUsableFlag() != null, ElectronicFence::getUsableFlag, queryElectronicFenceDto.getUsableFlag())
                .eq(StringUtils.isNotBlank(queryElectronicFenceDto.getFenceCode()), ElectronicFence::getFenceCode, queryElectronicFenceDto.getFenceCode())
                .eq(StringUtils.isNotBlank(queryElectronicFenceDto.getFenceCityCode()), ElectronicFence::getFenceCityCode, queryElectronicFenceDto.getFenceCityCode())
                .in(CollectionUtils.isNotEmpty(queryElectronicFenceDto.getCityCodeSet()), ElectronicFence::getFenceCityCode, queryElectronicFenceDto.getCityCodeSet())
                .eq(StringUtils.isNotBlank(queryElectronicFenceDto.getFenceName()), ElectronicFence::getFenceName, queryElectronicFenceDto.getFenceName())
                .eq(queryElectronicFenceDto.getFenceType() != null, ElectronicFence::getFenceType, queryElectronicFenceDto.getFenceType())
                .eq(StringUtils.isNotBlank(queryElectronicFenceDto.getFenceProcessStatus()), ElectronicFence::getFenceProcessStatus, queryElectronicFenceDto.getFenceProcessStatus())
                .ge(queryElectronicFenceDto.getCreateTimeStart() != null, ElectronicFence::getCreateTime, queryElectronicFenceDto.getCreateTimeStart())
                .le(queryElectronicFenceDto.getCreateTimeEnd() != null, ElectronicFence::getCreateTime, queryElectronicFenceDto.getCreateTimeEnd())
                .ge(queryElectronicFenceDto.getApplicableStartTime() != null, ElectronicFence::getFenceStartTime, queryElectronicFenceDto.getApplicableStartTime())
                .le(queryElectronicFenceDto.getApplicableEndTime() != null, ElectronicFence::getFenceEndTime, queryElectronicFenceDto.getApplicableEndTime());
        if (StringUtils.isNotBlank(queryElectronicFenceDto.getCompanyType()) || StringUtils.isNotBlank(queryElectronicFenceDto.getCompanyName())) {
            QueryCompanyInfoDto queryCompanyInfoDto = new QueryCompanyInfoDto();
            queryCompanyInfoDto.setCompanyType(queryElectronicFenceDto.getCompanyType());
            queryCompanyInfoDto.setCompanyName(queryElectronicFenceDto.getCompanyName());
            List<CompanyInfo> list = iCompanyInfoService.queryCompanyList(queryCompanyInfoDto);
            Set<Long> collect = list.stream().map(CompanyInfo::getId).collect(Collectors.toSet());
            Set<String> companyCode = list.stream().map(CompanyInfo::getCompanyCode).collect(Collectors.toSet());
            if (CollectionUtils.isEmpty(collect)) {
                collect.add(-1L);
            }
            if (queryElectronicFenceDto.getFenceType() == FenceTypeEnum.MYSELWL.getIntCode()) {
                lambdaQueryWrapper.in(ElectronicFence::getCompanyId, collect);
            } else {
                if (CollectionUtils.isNotEmpty(companyCode)) {
                    lambdaQueryWrapper.in(ElectronicFence::getCompanyCodes, companyCode);
                }
            }
        }
        return lambdaQueryWrapper;
    }

    /**
     * 围栏统计
     *
     * @param companyId 企业ID,为空查询所有企业
     * @return
     */
    @Override
    public ElectronicFenceStatisticsVo electronicFenceStatistics(Long companyId, Integer fenceType) {
        ElectronicFenceStatisticsVo electronicFenceStatisticsVo = new ElectronicFenceStatisticsVo();
        Integer fenceCount = queryEffectiveFenceCount(companyId, fenceType);
        Integer useFenceCount = electronicFenceMapper.queryUseFenceCount(companyId, fenceType);
        Integer FenceNotUsageCount = fenceCount - useFenceCount;
        BigDecimal FenceUsageRatio = new BigDecimal(0);
        if (fenceCount != null && fenceCount != 0) {
            FenceUsageRatio = new BigDecimal(useFenceCount).multiply(new BigDecimal(100)).divide(new BigDecimal(fenceCount), 2, BigDecimal.ROUND_DOWN);
        }
        electronicFenceStatisticsVo.setFenceUsageCount(useFenceCount);
        electronicFenceStatisticsVo.setFenceCount(fenceCount);
        electronicFenceStatisticsVo.setFenceNotUsageCount(FenceNotUsageCount);
        electronicFenceStatisticsVo.setFenceUsageRatio(FenceUsageRatio);

        if (fenceType != null && fenceType == FenceTypeEnum.GOVWL.getIntCode()) {
            BigDecimal sumArea = electronicFenceMapper.queryEffectiveFenceSumArea(companyId, fenceType);
            electronicFenceStatisticsVo.setFenceSumMileage(sumArea);
        } else {
            BigDecimal sumMileage = electronicFenceMapper.queryEffectiveFenceSumMileage(companyId, fenceType);
            electronicFenceStatisticsVo.setFenceSumMileage(sumMileage);
        }

        return electronicFenceStatisticsVo;
    }

    @Override
    public List<ElectronicFence> fenceApproveList(QueryElectronicFenceDto queryElectronicFenceDto, LoginUser currentUser) {
        List<ElectronicFence> list = electronicFenceMapper.selectList(getQW(queryElectronicFenceDto));
        //渲染企业数据
        Map<Long, CompanyInfo> companyMap = iCompanyInfoService.getCompanyMap();
        Set<Long> processIdSet = list.stream().map(ElectronicFence::getFenceProcessId).collect(Collectors.toSet());
        Map<Long, CurrentNodeVo> actionButtonMap = iFlowProcessService.queryActionButtonMap(processIdSet, currentUser);
        list.forEach(electronicFence -> {
            if (electronicFence.getCompanyId() != null) {
                CompanyInfo companyInfo = companyMap.get(electronicFence.getCompanyId());
                if (companyInfo != null) {
                    electronicFence.setCompanyType(companyInfo.getCompanyType());
                    electronicFence.setCompanyName(companyInfo.getCompanyName());
                }
                if (electronicFence.getFenceProcessId() != null && actionButtonMap.containsKey(electronicFence.getFenceProcessId())) {
                    electronicFence.setCurrentNode(actionButtonMap.get(electronicFence.getFenceProcessId()));
                }
            }
        });
        return list;
    }

    @Override
    public Map<String, ElectronicFence> queryElectronicFenceByFenceCode(Long companyId, Set<String> fenceCodeSet) {
        if (CollectionUtils.isEmpty(fenceCodeSet)) {
            return new HashMap<>();
        }
        List<ElectronicFence> electronicFences = electronicFenceMapper.selectList(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(companyId != null, ElectronicFence::getCompanyId, companyId)
                .eq(ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .in(ElectronicFence::getFenceCode, fenceCodeSet));
        Map<String, ElectronicFence> collect = electronicFences.stream().collect(Collectors.toMap(ElectronicFence::getFenceCode, t -> t, (t1, t2) -> t1));
        return collect;
    }

    @Override
    public R<Void> closeFence(Long companyId, String fenceCode) {
        ElectronicFence electronicFence = electronicFenceMapper.selectOne(Wrappers.lambdaQuery(ElectronicFence.class)
               // .eq(ElectronicFence::getCompanyId, companyId)
                .eq(ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .eq(ElectronicFence::getFenceCode, fenceCode)
                .last("limit 1"));
        if (electronicFence == null) {
            return R.error("围栏ID不存在");
        }
        electronicFenceMapper.update(null, Wrappers.lambdaUpdate(ElectronicFence.class)
                .eq(ElectronicFence::getCompanyId, companyId)
                .eq(ElectronicFence::getId, electronicFence.getId())
                .set(ElectronicFence::getUsableFlag, YesOrNoStatus.NO.getCode()));
        String fenceTypeText = Objects.equals(electronicFence.getFenceType(), 102) ? "企业围栏" : "非敏感区围栏";
        try {
            QueryCompanyInfoDto companyInfoDto = new QueryCompanyInfoDto();
            companyInfoDto.setCompanyType(CompanyType.CAR.getCode());
            List<CompanyInfo> companyInfoList = iCompanyInfoService.queryCompanyList(companyInfoDto);
            if (CollectionUtils.isNotEmpty(companyInfoList)) {
                for (CompanyInfo companyInfo : companyInfoList) {
                    CompanyInfoContext.setCompanyInfo(companyInfo);
                    AnnouncementNoticeReq announcementNoticeReq = new AnnouncementNoticeReq();
                    announcementNoticeReq.setCompanyId(companyId.toString());
                    announcementNoticeReq.setTitle("关闭围栏通知");
                    announcementNoticeReq.setContent("通知:政府端已关闭1个" + fenceTypeText + ",围栏编码：" + electronicFence.getFenceCode());
                    announcementNoticeReq.setPublishTime(LocalDateTime.now());
                    announcementNoticeReq.setType(2);
                    noticeCompanyClient.noticeCompany(announcementNoticeReq);
                }
            }
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }

        return R.success();
    }

    @Override
    public R<Void> openFence(Long companyId, String fenceCode) {
        ElectronicFence electronicFence = electronicFenceMapper.selectOne(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getCompanyId, companyId)
                .eq(ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .eq(ElectronicFence::getFenceCode, fenceCode)
                .last("limit 1"));
        if (electronicFence == null) {
            return R.error("围栏ID不存在");
        }
        electronicFenceMapper.update(null, Wrappers.lambdaUpdate(ElectronicFence.class)
                .eq(ElectronicFence::getId, electronicFence.getId())
                .eq(ElectronicFence::getCompanyId, companyId)
                .set(ElectronicFence::getUsableFlag, YesOrNoStatus.YES.getCode()));
        String fenceTypeText = Objects.equals(electronicFence.getFenceType(), 102) ? "企业围栏" : "非敏感区围栏";

        try {
            QueryCompanyInfoDto companyInfoDto = new QueryCompanyInfoDto();
            companyInfoDto.setCompanyType(CompanyType.CAR.getCode());
            List<CompanyInfo> companyInfoList = iCompanyInfoService.queryCompanyList(companyInfoDto);
            if (CollectionUtils.isNotEmpty(companyInfoList)) {
                for (CompanyInfo companyInfo : companyInfoList) {
                    CompanyInfoContext.setCompanyInfo(companyInfo);
                    AnnouncementNoticeReq announcementNoticeReq = new AnnouncementNoticeReq();
                    announcementNoticeReq.setCompanyId(companyId.toString());
                    announcementNoticeReq.setTitle("开启围栏通知");
                    announcementNoticeReq.setBusinessType(NoticeBusinessTypeEnum.ELECTRONIC_FENCE.getBusinessType());
                    announcementNoticeReq.setContent("通知:已开启1个" + fenceTypeText + "," + electronicFence.getFenceCode() + "围栏");
                    announcementNoticeReq.setPublishTime(LocalDateTime.now());
                    announcementNoticeReq.setType(2);
                    noticeCompanyClient.noticeCompany(announcementNoticeReq);
                }
            }
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
        return R.success();
    }

    @Override
    public R<Void> closeAllFence(Long companyId, String fenceType) {
        electronicFenceMapper.update(null, Wrappers.lambdaUpdate(ElectronicFence.class)
                //.eq(ElectronicFence::getCompanyId, companyId)
                .eq(StringUtils.isNotBlank(fenceType), ElectronicFence::getFenceType, Integer.valueOf(fenceType))
                .set(ElectronicFence::getUsableFlag, YesOrNoStatus.NO.getCode()));
        List<ElectronicFence> electronicFenceList = electronicFenceMapper.selectList(Wrappers.lambdaUpdate(ElectronicFence.class)
               // .eq(ElectronicFence::getCompanyId, companyId)
                .eq(ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .eq(ElectronicFence::getFenceType, Integer.valueOf(fenceType)));
        if (CollectionUtils.isEmpty(electronicFenceList)) {
            return R.success();
        }
        List<String> electronicFenceCodes = electronicFenceList.stream().map(ElectronicFence::getFenceCode).collect(Collectors.toList());
        String result = String.join(",", electronicFenceCodes);
        String fenceTypeText = Objects.equals(fenceType, "102") ? "企业围栏" : "非敏感区围栏";
        try {
            QueryCompanyInfoDto companyInfoDto = new QueryCompanyInfoDto();
            companyInfoDto.setCompanyType(CompanyType.CAR.getCode());
            List<CompanyInfo> companyInfoList = iCompanyInfoService.queryCompanyList(companyInfoDto);
            if (CollectionUtils.isNotEmpty(companyInfoList)) {
                for (CompanyInfo companyInfo : companyInfoList) {
                    CompanyInfoContext.setCompanyInfo(companyInfo);
                    AnnouncementNoticeReq announcementNoticeReq = new AnnouncementNoticeReq();
                    announcementNoticeReq.setCompanyId(companyId.toString());
                    announcementNoticeReq.setTitle("关闭围栏通知");
                    announcementNoticeReq.setBusinessType(NoticeBusinessTypeEnum.ELECTRONIC_FENCE.getBusinessType());
                    announcementNoticeReq.setContent("通知:政府端已关闭" + electronicFenceCodes.size() + "个" + fenceTypeText + ",围栏编码：" + result);
                    announcementNoticeReq.setPublishTime(LocalDateTime.now());
                    announcementNoticeReq.setType(2);
                    noticeCompanyClient.noticeCompany(announcementNoticeReq);
                }
            }
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
        return R.success();
    }


    private List<ElectronicFenceFile> fileConvertPoint(List<ElectronicFenceFile> fileList) {
        Map<Boolean, List<ElectronicFenceFile>> collect = fileList.stream().collect(Collectors.partitioningBy(e -> StringUtils.isNotBlank(e.getFenceFileAddr()) && StringUtils.isBlank(e.getFenceAreaPoint())));
        if (!collect.containsKey(true)) {
            return fileList;
        }
        List<ElectronicFenceFile> electronicFenceFileList = new ArrayList<>();
        collect.get(true).stream().forEach(electronicFenceFile -> {
            // List<List<CaPoint>> lists = GeoHelper.parseFence(electronicFenceFile.getFenceFileAddr());
            List<List<CaPoint>> lists = GeoHelper.parseFenceData(electronicFenceFile.getFenceAreaPoint(), electronicFenceFile.getFenceFileAddr());
            lists.stream().forEach(list -> {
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

    private ElectronicFence SaveGovFenceData(InputElectronicFenceFile inputFence) throws JsonProcessingException {
        ElectronicFence outfence = null;
        Random random = new Random();
        do {
            if (null == inputFence.getGeom()) break;
            String fenceData = inputFence.getGeom();
            List<List<CaPoint>> tmpList = new ArrayList<>();
            switch (inputFence.getFileType()) {
                case "shp":
                    tmpList = WktToPointsUtil.parsePolygonRings(WktToPointsUtil.convertPolygonToJson(fenceData));
                    break;
                case "conf":
                    //解析conf
                    tmpList = WktToPointsUtil.parsePolygonRings(WktToPointsUtil.convertPolygonToJson(fenceData));

                    if (CollectionUtils.isEmpty(tmpList)) {
                        tmpList = GeoHelper.parseFenceData(fenceData, null);
                    }
                    break;
                case "geojson":
                    //解析geo
                    tmpList = Collections.singletonList(GeoJSONParserUtil.getCaPointList(fenceData));
                    break;
            }
            if (null == tmpList) break;
            String strGeo = GeoHelper.MakeFenceData(tmpList.get(0));
            if (strGeo.isEmpty()) break;
            // 生成围栏code
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
            String fenceCode = "GOVERN" + "_" + sdf.format(new Date()) + "_" + "R101" + "_" + String.format("%04d", random.nextInt(99999));

            // 判断围栏code是否已存在
            ElectronicFence electronicFence = electronicFenceMapper.selectOne(Wrappers.lambdaQuery(ElectronicFence.class)
                    .eq(ElectronicFence::getFenceCode, fenceCode)
                    .eq(ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                    .last("limit 1"));
            if (electronicFence != null) {
                break;
            }
            outfence = new ElectronicFence();
            outfence.setCompanyId(0L);
            outfence.setFenceCode(fenceCode);
            outfence.setFenceName(fenceCode);
            //double tmp_eare = ConvexHull.planarPolygonAreaMeters(tmpList.get(0));
            double tmp_eare = ConvexHull.calculatePolygonArea(tmpList);
            outfence.setFenceArea(new BigDecimal(tmp_eare).setScale(2, RoundingMode.HALF_UP));
            double tmp_length = ConvexHull.calculateTotalPerimeter(tmpList);
            outfence.setMileage(new BigDecimal(tmp_length).setScale(2, RoundingMode.HALF_UP));
            outfence.setFenceCityCode(inputFence.getAreaCode());
            outfence.setFenceCityName(inputFence.getAreaName());
            outfence.setFenceType(101);
            outfence.setUsableFlag(1);
            outfence.setIsDel(DeleteStatus.DELETED.getCode());
            outfence.setCreateTime(LocalDateTime.now());
            outfence.setUpdateTime(LocalDateTime.now());
            int i = electronicFenceMapper.insert(outfence);
            if (i < 1) break;
            List<ElectronicFenceFile> tmplist = new ArrayList<>();
            // 判断数据是否环
            List<CaPoint> points = JSON.parseArray(strGeo, CaPoint.class);
            List<List<CaPoint>> finalResult = MultiSplitWithClosureUtil.processCoordinates(points);
            if (inputFence.getFileType().equals("conf") || inputFence.getFileType().equals("shp")) {
                finalResult = tmpList;
            }
            if (CollectionUtils.isNotEmpty(finalResult)) {
                for (List<CaPoint> pointList : finalResult) {
                    ElectronicFenceFile newitem1 = new ElectronicFenceFile();
                    newitem1.setFenceAreaPoint(String.valueOf(GeoHelper.MakeFenceData(pointList)));
                    newitem1.setFenceCode(outfence.getFenceCode());
                    newitem1.setFenceFileType(702);
                    newitem1.setCreateTime(LocalDateTime.now());
                    newitem1.setUpdateTime(LocalDateTime.now());
                    iElectronicFenceFileService.insert(newitem1);
                    tmplist.add(newitem1);
                }
            }
            outfence.setFenceFileList(tmplist);

        } while (false);
        return outfence;
    }

    @Override
    public R<Boolean> validTimeSetting(String companyCodes, LocalDateTime startTime, LocalDateTime endTime, String fenceCode) {
        ElectronicFence electronicFence = electronicFenceMapper.selectOne(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getFenceCode, fenceCode)
                .eq(ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .eq(ElectronicFence::getFenceType, FenceTypeEnum.GOVWL.getIntCode())
                .last("limit 1"));
        if (electronicFence == null) {
            return R.error("围栏code错误，数据不存在");
        }
        // 设置围栏有效时间
        electronicFence.setFenceStartTime(startTime);
        electronicFence.setFenceEndTime(endTime);
        electronicFence.setCompanyCodes(companyCodes);
        int res = electronicFenceMapper.updateById(electronicFence);
        if (res > 0) {
            // 同步到企业端
            ElectronicFenceBody fenceBody = new ElectronicFenceBody();
            BeanUtils.copyProperties(electronicFence, fenceBody);
            try {
                QueryCompanyInfoDto companyInfoDto = new QueryCompanyInfoDto();
                companyInfoDto.setCompanyType(CompanyType.CAR.getCode());
                List<CompanyInfo> companyInfoList = iCompanyInfoService.queryCompanyList(companyInfoDto);
                if (CollectionUtils.isNotEmpty(companyInfoList)) {
                    for (CompanyInfo companyInfo : companyInfoList) {
                        CompanyInfoContext.setCompanyInfo(companyInfo);
                        companyElectronicFenceClient.validTimeSetting(fenceBody);
                    }
                }
            } finally {
                CompanyInfoContext.removeCompanyInfo();
            }
            return R.success(true);
        } else {
            return R.error("设置失败");
        }

    }

    //
    private boolean DownFenceData(List<ElectronicFence> list) {
        boolean restat = false;
        do {
            List<ElectronicFenceReq> reslist = new ArrayList<>();
            for (ElectronicFence item : list) {
                ElectronicFenceReq newitem = new ElectronicFenceReq();
                BeanUtils.copyProperties(item, newitem);
                List<ElectronicFenceFileReq> fenceFileReqs = new ArrayList<>();
                if (CollectionUtils.isNotEmpty(item.getFenceFileList())) {
                    for (ElectronicFenceFile fenceFile : item.getFenceFileList()) {
                        ElectronicFenceFileReq fenceFileReq = new ElectronicFenceFileReq();
                        BeanUtils.copyProperties(fenceFile, fenceFileReq);
                        fenceFileReqs.add(fenceFileReq);
                    }
                }
                newitem.setFenceFileList(fenceFileReqs);
                reslist.add(newitem);
            }
            if (null == reslist || reslist.isEmpty()) break;
            try {
                QueryCompanyInfoDto companyInfoDto = new QueryCompanyInfoDto();
                companyInfoDto.setCompanyType(CompanyType.CAR.getCode());
                List<CompanyInfo> companyInfoList = iCompanyInfoService.queryCompanyList(companyInfoDto);
                if (CollectionUtils.isNotEmpty(companyInfoList)) {
                    for (CompanyInfo companyInfo : companyInfoList) {
                        CompanyInfoContext.setCompanyInfo(companyInfo);
                        companyElectronicFenceClient.downGovFenceList(reslist);
                    }
                }
            } finally {
                CompanyInfoContext.removeCompanyInfo();
            }
            restat = true;
        } while (false);
        return restat;
    }

    @Override
    public R<List<ElectronicFence>> inputFenceFile(MultipartFile fencefile, String fenceName, String fileType, String areaCode, String areaName) throws IOException {

        // 1. 增强参数校验
        // 判断文件是否是空文件
        if (FileUtils.isEmptyFile(fencefile)) {
            // 文件为空，返回错误信息
            return R.error("文件大小为0，请确认是否是空文件");
        }
//        if (areaCode == null || areaCode.trim().isEmpty()) {
//            return R.error("区域编码不能为空");
//        }

        // 2. 使用线程安全集合处理并行流
        List<InputTaskFenceDto> reslist = Collections.synchronizedList(new ArrayList<>());
        List<ElectronicFence> newFenceList = Collections.synchronizedList(new ArrayList<>());

        try {
            List<InputElectronicFenceFile> fileList = Collections.emptyList();

            // 3. 统一文件处理逻辑分支
            if ("shp".equals(fileType)) {
                fileList = processShpFile(fencefile, fileType, fenceName, areaCode, areaName);
            } else if ("conf".equals(fileType)) {
                fileList = processJsonFile(fencefile, fileType, fenceName, areaCode, areaName);
            } else if ("geojson".equals(fileType)) {
                fileList = processGeoJsonFile(fencefile, fileType, fenceName, areaCode, areaName);
            } else {
                return R.error("暂不支持此文件格式类型；" + fileType);
            }

            // 4. 统一数据处理流程，消除重复代码
            processFileList(fileList, reslist, newFenceList);
            // 5. 企业端数据同步 上传暂不同步 获取地区之后再同步
            // syncEnterpriseData(newFenceList);
        } catch (JsonProcessingException e) {
            log.error("JSON解析失败，文件内容格式错误: {}", e.getOriginalMessage());
            return R.error("文件格式错误，请检查文件内容");
        } catch (IOException e) {
            log.error("文件读取失败: {}", e.getMessage());
            return R.error("文件处理失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("处理文件时发生未知错误: {}", e.getMessage());
            return R.error("系统错误，请稍后重试");
        }

        return R.success(newFenceList);
    }

    /**
     * 处理SHP格式文件
     */
    private List<InputElectronicFenceFile> processShpFile(MultipartFile fencefile, String fileType, String fenceName, String areaCode, String areaName) throws IOException {
        File file = FileConverterUtil.multipartToFile(fencefile);
        List<Map<String, Object>> mapList = ShpToListConverterUtil.convertShpToMapList(file);

        return mapList.stream()
                .map(item -> createFenceFile(item, fileType, fenceName, areaCode, areaName))
                .collect(Collectors.toList());
    }

    /**
     * 处理JSON格式文件
     */
    private List<InputElectronicFenceFile> processJsonFile(MultipartFile fencefile, String fileType, String fenceName, String areaCode, String areaName) throws IOException {
        try (InputStream inputStream = fencefile.getInputStream();
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

            // 使用更高效的字符读取方式
            String content = reader.lines().collect(Collectors.joining());

            List<InputElectronicFenceFile> fileList = OBJECT_MAPPER.readValue(
                    content,
                    new TypeReference<List<InputElectronicFenceFile>>() {
                    }
            );
            log.info("围栏数据{}", fileList);
            for (InputElectronicFenceFile fenceFile : fileList) {
                fenceFile.setFenceType(FenceTypeEnum.GOVWL.getIntCode());
                fenceFile.setAreaCode(areaCode);
                fenceFile.setFileType(fileType);
                fenceFile.setAreaName(areaName);
                fenceFile.setId(fenceName);
            }
            return fileList;
        }
    }


    /**
     * 处理geojson格式文件
     */
    private List<InputElectronicFenceFile> processGeoJsonFile(MultipartFile fencefile, String fileType, String fenceName, String areaCode, String areaName) throws IOException {
        try (InputStream inputStream = fencefile.getInputStream();
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

            // 使用更高效的字符读取方式
            String content = reader.lines().collect(Collectors.joining());

            List<Map<String, Object>> mapList = GeoJSONParserUtil.getjsonStingList(content);
            List<InputElectronicFenceFile> fileList = new ArrayList<>();
            for (Map<String, Object> map : mapList) {
                InputElectronicFenceFile fenceFile = new InputElectronicFenceFile();
                fenceFile.setFenceType(FenceTypeEnum.GOVWL.getIntCode());
                fenceFile.setAreaCode(areaCode);
                fenceFile.setGeom(JSON.toJSONString(map.get("geometry")));
                fenceFile.setFileType(fileType);
                fenceFile.setAreaName(areaName);
                fenceFile.setId(fenceName);
                fileList.add(fenceFile);
            }
            return fileList;
        }
    }

    /**
     * 创建电子围栏文件对象
     */
    private InputElectronicFenceFile createFenceFile(Map<String, Object> item, String fileType, String fenceName, String areaCode, String areaName) {
        InputElectronicFenceFile fenceFile = new InputElectronicFenceFile();
        fenceFile.setFenceType(FenceTypeEnum.GOVWL.getIntCode());
        fenceFile.setGeom(Objects.toString(item.get("geometry"), ""));
        fenceFile.setAreaCode(areaCode);
        fenceFile.setFileType(fileType);
        fenceFile.setAreaName(areaName);
        fenceFile.setId(fenceName);
        log.info("导入文件信息 fenceFile{}", fenceFile);
        return fenceFile;
    }

    /**
     * 企业端数据同步
     */
    private void syncEnterpriseData(List<ElectronicFence> newFenceList) {
        if (!newFenceList.isEmpty()) {
            // 异步执行企业端同步，避免阻塞主线程
            new Thread(() -> {
                try {
                    DownFenceData(newFenceList); // 同步到企业端
                    log.info("成功同步 {} 条围栏数据到企业端", newFenceList.size());
                } catch (Exception e) {
                    log.error("企业端数据同步失败: {}", e.getMessage());
                }
            }).start();
        }
    }

    @Override
    public void insetTaskFence(List<AddTaskFenceReq> taskFenceList) {
        if (CollectionUtils.isEmpty(taskFenceList)) {
            return;
        }

        // 获取所有现有的电子围栏
        List<ElectronicFence> electronicFenceList = electronicFenceMapper.selectList(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getIntCode()));
        Map<String, ElectronicFence> existingFenceMap = electronicFenceList.stream()
                .collect(Collectors.toMap(
                        ElectronicFence::getFenceCode,
                        fence -> fence,
                        (existing, replacement) -> {
                            // 当遇到重复 key 时，保留现有的记录（或者根据业务逻辑选择）
                            log.warn("发现重复的 fenceCode: {}，保留 ID 为 {} 的记录",
                                    existing.getFenceCode(), existing.getId());
                            return existing;

                        }
                ));

        // 处理每个任务围栏
        for (AddTaskFenceReq addTaskFenceDto : taskFenceList) {
            String fenceCode = addTaskFenceDto.getFenceCode();

            if (existingFenceMap.containsKey(fenceCode)) {
                // 更新已存在的围栏
                updateExistingFence(addTaskFenceDto, existingFenceMap.get(fenceCode));
            } else {
                // 插入新的围栏
                insertNewFence(addTaskFenceDto);
            }
        }
    }

    @Override
    public R<Void> closeAllFenceByCompany(Long companyId, String fenceType) {
        electronicFenceMapper.update(null, Wrappers.lambdaUpdate(ElectronicFence.class)
                .eq(ElectronicFence::getCompanyId, companyId)
                .eq(StringUtils.isNotBlank(fenceType), ElectronicFence::getFenceType, Integer.valueOf(fenceType))
                .set(ElectronicFence::getUsableFlag, YesOrNoStatus.NO.getCode()));
        return R.success();
    }

    @Override
    public R<Void> closeFenceByCompany(Long companyId, String fenceCode) {
        ElectronicFence electronicFence = electronicFenceMapper.selectOne(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getCompanyId, companyId)
                .eq(ElectronicFence::getFenceCode, fenceCode)
                .eq(ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .last("limit 1"));
        if (electronicFence == null) {
            return R.error("围栏ID不存在");
        }
        electronicFenceMapper.update(null, Wrappers.lambdaUpdate(ElectronicFence.class)
                .eq(ElectronicFence::getCompanyId, companyId)
                .eq(ElectronicFence::getId, electronicFence.getId())
                .set(ElectronicFence::getUsableFlag, YesOrNoStatus.NO.getCode()));
        return R.success();
    }

    @Override
    public R<Void> openFenceByCompany(Long companyId, String fenceCode) {
        ElectronicFence electronicFence = electronicFenceMapper.selectOne(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getCompanyId, companyId)
                .eq(ElectronicFence::getFenceCode, fenceCode)
                .eq(ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .last("limit 1"));
        if (electronicFence == null) {
            return R.error("围栏ID不存在");
        }
        electronicFenceMapper.update(null, Wrappers.lambdaUpdate(ElectronicFence.class)
                .eq(ElectronicFence::getId, electronicFence.getId())
                .eq(ElectronicFence::getCompanyId, companyId)
                .set(ElectronicFence::getUsableFlag, YesOrNoStatus.YES.getCode()));
        return R.success();
    }

    @Override
    public R<Void> synFence() {
        List<ElectronicFence> electronicFenceList = electronicFenceMapper.selectList(Wrappers.lambdaQuery(ElectronicFence.class)
                .eq(ElectronicFence::getFenceType, FenceTypeEnum.GOVWL.getIntCode())
                .eq(ElectronicFence::getIsDel, DeleteStatus.ACTIVE.getCode()));
        if (electronicFenceList == null) {
            return R.error("围栏数据不存在");
        }
        //查询围栏文件数据
        for (ElectronicFence fence : electronicFenceList) {
            List<ElectronicFenceFile> fileList = iElectronicFenceFileService.list(Wrappers.lambdaQuery(ElectronicFenceFile.class)
                    .eq(ElectronicFenceFile::getFenceCode, fence.getFenceCode()));
            fence.setFenceFileList(fileList);
        }
        // 5. 企业端数据同步
        syncEnterpriseData(electronicFenceList);
        return R.success();
    }


    /**
     * 更新已存在的电子围栏
     */
    private void updateExistingFence(AddTaskFenceReq addTaskFenceDto, ElectronicFence existingFence) {
        if (existingFence.getFenceType().equals(FenceTypeEnum.MYSELWL.getIntCode())) {
            // 更新 ElectronicFence 基本信息
            ElectronicFence electronicFence = new ElectronicFence();
            BeanUtils.copyProperties(addTaskFenceDto, electronicFence);
            electronicFence.setId(existingFence.getId()); // 保持原有ID
            electronicFence.setUpdateTime(LocalDateTime.now());
            electronicFence.setFenceCityCode(addTaskFenceDto.getEareCode());
            electronicFence.setFenceCityName(addTaskFenceDto.getEareName());
            electronicFence.setFenceArea(addTaskFenceDto.getFenceArea());
            electronicFence.setMileage(addTaskFenceDto.getMileage());
            electronicFenceMapper.updateById(electronicFence);
            // 更新或插入 ElectronicFenceFile
            updateElectronicFenceFile(addTaskFenceDto);
        }
    }

    /**
     * 插入新的电子围栏
     */
    private void insertNewFence(AddTaskFenceReq addTaskFenceDto) {
        // 插入新的 ElectronicFence
        ElectronicFence electronicFence = new ElectronicFence();
        BeanUtils.copyProperties(addTaskFenceDto, electronicFence);
        electronicFence.setCreateTime(LocalDateTime.now());
        electronicFence.setFenceCityCode(addTaskFenceDto.getEareCode());
        electronicFence.setFenceCityName(addTaskFenceDto.getEareName());
        electronicFence.setFenceCode(addTaskFenceDto.getFenceCode());
        electronicFence.setFenceName(addTaskFenceDto.getFenceCode());
        electronicFence.setFenceProcessStatus(ProcessStatus.SQTG.getCode());
        electronicFence.setFenceType(FenceTypeEnum.MYSELWL.getIntCode());
        electronicFence.setStatus(ElectronicFenceStatusEnum.NOT_USABLE.getStatus());
        electronicFence.setUsableFlag(1);

        electronicFenceMapper.insert(electronicFence);

        if (Strings.isBlank(addTaskFenceDto.getFenceData())) {
            return;
        }
        JSONArray jsonArray = WktToPointsUtil.convertJsonStringToJsonArray(addTaskFenceDto.getFenceData());
        if (jsonArray != null) {
            for (int i = 0; i < jsonArray.size(); i++) {
                ElectronicFenceFile electronicFenceFile = new ElectronicFenceFile();
                electronicFenceFile.setCreateTime(LocalDateTime.now());
                electronicFenceFile.setFenceAreaPoint(jsonArray.getString(i));
                electronicFenceFile.setFenceCode(addTaskFenceDto.getFenceCode());
                electronicFenceFile.setFenceFileType(702);
                electronicFenceFile.setCompanyId(addTaskFenceDto.getCompanyId());
                iElectronicFenceFileService.save(electronicFenceFile);
            }
        }
    }

    /**
     * 更新电子围栏文件
     */
    private void updateElectronicFenceFile(AddTaskFenceReq addTaskFenceDto) {
        // 根据 fenceCode 查询是否已存在对应的文件记录

        LambdaQueryWrapper<ElectronicFenceFile> fileWrapper = new LambdaQueryWrapper<>();
        fileWrapper.eq(ElectronicFenceFile::getFenceCode, addTaskFenceDto.getFenceCode());
        List<ElectronicFenceFile> electronicFenceFiles = iElectronicFenceFileService.list(fileWrapper);
        List<Long> existingFileIds = electronicFenceFiles.stream().map(ElectronicFenceFile::getId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(existingFileIds)) {
            electronicFenceFileMapper.deleteBatchIds(existingFileIds);
        }

        if (Strings.isBlank(addTaskFenceDto.getFenceData())) {
            return;
        }
        JSONArray jsonArray = WktToPointsUtil.convertJsonStringToJsonArray(addTaskFenceDto.getFenceData());
        if (jsonArray != null) {
            for (int i = 0; i < jsonArray.size(); i++) {
                // 插入新的文件记录
                ElectronicFenceFile electronicFenceFile = new ElectronicFenceFile();
                electronicFenceFile.setCreateTime(LocalDateTime.now());
                electronicFenceFile.setFenceAreaPoint(jsonArray.getString(i));
                electronicFenceFile.setFenceCode(addTaskFenceDto.getFenceCode());
                electronicFenceFile.setFenceFileType(702);
                electronicFenceFile.setCompanyId(addTaskFenceDto.getCompanyId());
                iElectronicFenceFileService.save(electronicFenceFile);
            }
        }
    }


    private List<ElectronicFence> processFileList(List<InputElectronicFenceFile> fileList,
                                                  List<InputTaskFenceDto> reslist,
                                                  List<ElectronicFence> newFenceList) {
        int parallelThreshold = 100;
        List<ElectronicFence> processedList = new ArrayList<>();

        if (fileList.size() > parallelThreshold) {
            // 并行处理大数据量
            processedList = fileList.parallelStream()
                    .map(item -> processFenceItem(item, reslist))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        } else {
            // 串行处理小数据量
            processedList = fileList.stream()
                    .map(item -> processFenceItem(item, reslist))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }

        newFenceList.addAll(processedList);
        return newFenceList;
    }

    // 优化后的处理方法
    private ElectronicFence processFenceItem(InputElectronicFenceFile item,
                                             List<InputTaskFenceDto> reslist) {
        InputTaskFenceDto newitem = new InputTaskFenceDto();
        newitem.setFenceCode(item.getId());
        newitem.setFenceType(item.getFenceType());
        newitem.setVerifyStatus(1); // 假设重复设置VerifyStatus是一个设定，否则可能需要调整
        newitem.setFenceData(item.getGeom());
        reslist.add(newitem); // 保留添加到reslist的操作

        try {
            return SaveGovFenceData(item);
        } catch (Exception e) {
            log.error("保存电子围栏数据失败: {}", e.getMessage());
            return null;
        }
    }
}




