package io.boot.fast.services.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.company.model.req.AnnouncementNoticeReq;
import io.boot.fast.api.government.model.CompanyRegisterResult;
import io.boot.fast.api.government.model.req.CompanyInfoReq;
import io.boot.fast.api.government.model.res.AptitudeCountRes;
import io.boot.fast.api.government.model.res.CompanyListRes;
import io.boot.fast.api.government.model.res.TaskErrorReviewRes;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.DateUtil;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.sign.DigestUtils;
import io.boot.fast.common.utils.uuid.UUID;
import io.boot.fast.dao.domain.dto.CompanyListDto;
import io.boot.fast.dao.domain.dto.QueryCarManageDto;
import io.boot.fast.dao.domain.dto.QueryCompanyInfoDto;
import io.boot.fast.dao.domain.dto.SysDictDataDto;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.domain.vo.AptitudeCountVo;
import io.boot.fast.dao.domain.vo.CompanyListVo;
import io.boot.fast.dao.domain.vo.CompanyStatisticsVo;
import io.boot.fast.dao.domain.vo.QueryCarManageVo;
import io.boot.fast.dao.mapper.CompanyInfoMapper;
import io.boot.fast.dao.repository.CompanyInfoRepository;
import io.boot.fast.services.domain.vo.company.CompanyOverviewVo;
import io.boot.fast.services.feign.CompanyInfoContext;
import io.boot.fast.services.feign.client.*;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.helper.SecurityUtils;
import io.boot.fast.services.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author qq
 */
@Service
@Slf4j
public class CompanyInfoServiceImpl extends ServiceImpl<CompanyInfoMapper, CompanyInfo> implements ICompanyInfoService {

    @Resource
    private CompanyInfoMapper companyInfoMapper;

    @Resource
    private CompanyInfoRepository companyInfoRepository;

    @Resource
    private ServerVerifyClient serverVerifyClient;

    @Resource
    private CompanySwitchClient companySwitchClient;

    @Resource
    private ITaskErrorInfoService iTaskErrorInfoService;

    @Resource
    private ITaskErrorBaseService taskErrorBaseService;

    @Resource
    private ICarInfoService iCarInfoService;

    @Resource
    private ICompanyAptitudeService companyAptitudeService;

    @Autowired
    private ISysDictDataService iSysDictDataService;

    @Resource
    private IFlowProcessService flowProcessService;

    @Autowired
    private TaskErrorReviewClientGovern reviewClientGovern;

    @Autowired
    private NoticeCompanyClient noticeCompanyClient;

    @Autowired
    private ICompanyCoefficientConfigService coefficientConfigService;

    @Autowired
    private ICompanyScoreLogService companyScoreLogService;

    @Autowired
    private CarListClient carListClient;

    @Autowired
    private ITaskInfoService iTaskInfoService;

    @Override
    public List<CompanyInfo> queryCompanyList(QueryCompanyInfoDto queryCompanyInfoDto) {
        List<CompanyInfo> list = companyInfoMapper.selectList(getQW(queryCompanyInfoDto));
        return list;
    }

    @Override
    public CompanyInfo selectByName(String companyName) {
        LambdaQueryWrapper<CompanyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.isNotNull(companyName), CompanyInfo::getCompanyName, companyName);
        wrapper.eq(CompanyInfo::getIsDel, DeleteStatus.ACTIVE.getCode());
        List<CompanyInfo> companyInfoList = companyInfoMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(companyInfoList)) {
            return null;
        }
        return companyInfoList.get(0);
    }

    @Override
    public CompanyInfo selectByCode(String companyCode) {
        LambdaQueryWrapper<CompanyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.isNotNull(companyCode), CompanyInfo::getCompanyCode, companyCode);
        List<CompanyInfo> companyInfoList = companyInfoMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(companyInfoList)) {
            return null;
        }
        return companyInfoList.get(0);
    }

    @Override
    public CompanyRegisterResult register(CompanyInfo companyInfo) {
        if (selectByName(companyInfo.getCompanyName()) != null) {
            throw new BusinessException("企业已注册");
        }
        try {
            CompanyInfoContext.setCompanyInfo(companyInfo);
            R<Boolean> result = serverVerifyClient.serverVerify();
            if (!result.isSuccess() || !result.getData()) {
                throw new BusinessException("企业注册地址不可用");
            }
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
        companyInfo.setAccessKey(UUID.fastUUID().toString(true));
        companyInfo.setAccessSecret(DigestUtils.sha256DigestAsHex(UUID.fastUUID().toString()));

        companyInfo.setCompanyStats(YesOrNoStatus.NO.getStringCode());
        companyInfo.setCompanyScore(100.0);

        CompanyInfo db = companyInfoRepository.save(companyInfo);
        CompanyRegisterResult result = new CompanyRegisterResult();
        result.setCompanyId(db.getId());
        result.setCompanyCode(db.getCompanyCode());
        result.setAccessKey(db.getAccessKey());
        result.setAccessSecret(db.getAccessSecret());
        return result;
    }

    @Override
    public CompanyInfo selectByAccessKey(String accessKey) {
        if (StringUtils.isEmpty(accessKey)) {
            return null;
        }
        LambdaQueryWrapper<CompanyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyInfo::getAccessKey, accessKey);
        wrapper.eq(CompanyInfo::getIsDel, DeleteStatus.ACTIVE.getCode());
        List<CompanyInfo> companyInfoList = companyInfoMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(companyInfoList)) {
            return null;
        }
        return companyInfoList.get(0);
    }

    @Override
    public Map<Long, CompanyInfo> getCompanyMap() {
        List<CompanyInfo> companyInfoList = this.list(Wrappers.lambdaQuery(CompanyInfo.class)
                .eq(CompanyInfo::getIsDel, DeleteStatus.ACTIVE.getIntCode()));
        if (CollectionUtils.isEmpty(companyInfoList)) {
            return Collections.emptyMap();
        }
        return companyInfoList.stream().collect(Collectors.toMap(CompanyInfo::getId, Function.identity()));
    }

    @Override
    public Map<String, CompanyInfo> getCompanyCodeMap() {
        List<CompanyInfo> companyInfoList = this.list(Wrappers.lambdaQuery(CompanyInfo.class)
                .eq(CompanyInfo::getIsDel, DeleteStatus.ACTIVE.getIntCode()));
        if (CollectionUtils.isEmpty(companyInfoList)) {
            return Collections.emptyMap();
        }
        return companyInfoList.stream().collect(Collectors.toMap(CompanyInfo::getCompanyCode, Function.identity()));
    }

    @Override
    public CompanyOverviewVo overview() {
        int carTypeNum = 0;
        int supportTypeNum = 0;
        int abnormalNum = 0;
        List<Map<String, Object>> list = companyInfoMapper.companyOverview();
        if (!CollectionUtils.isEmpty(list)) {
            for (Map<String, Object> map : list) {
                Object companyType = map.get("company_type");
                if (Objects.isNull(companyType)) {
                    continue;
                }
                Object totalCount = map.get("total_count");
                Object abnormalCount = map.get("abnormal_count");
                if (CompanyType.CAR.getCode().equals(companyType.toString())) {
                    if (Objects.nonNull(totalCount)) {
                        carTypeNum += Integer.parseInt(totalCount.toString());
                    }
                } else if (CompanyType.SERVICE.getCode().equals(companyType.toString())) {
                    if (Objects.nonNull(totalCount)) {
                        supportTypeNum += Integer.parseInt(totalCount.toString());
                    }
                }
                if (abnormalCount != null) {
                    abnormalNum += Integer.parseInt(abnormalCount.toString());
                }
            }
        }
        return new CompanyOverviewVo(carTypeNum, supportTypeNum, abnormalNum);
    }

    @Override
    public List<CompanyListVo> selectPageList(CompanyListDto param) {
        List<CompanyListVo> list = companyInfoMapper.selectPageList(param);
        Map<String, String> companyTypeMap = DictHelper.getDictMap(DictTypeConstants.COMPANY_TYPE);
        Map<String, String> aptitudeStatusMap = DictHelper.getDictMap(DictTypeConstants.COMPANY_APTITUDE_STATUS);
        for (CompanyListVo vo : list) {
            vo.setCompanyTypeText(companyTypeMap.get(vo.getCompanyType()));
            List<String> aptitudeApprovalStatusList = vo.getAptitudeApprovalStatusList();
            if (CollectionUtils.isEmpty(aptitudeApprovalStatusList)) {
                //为空即未上传资质
                vo.setCompanyAptitudeStats(CompanyAptitudeStatus.NOT_UPLOADED.getCode());
                vo.setCompanyAptitudeStatsText(aptitudeStatusMap.get(CompanyAptitudeStatus.NOT_UPLOADED.getDictCode()));
            } else if (aptitudeApprovalStatusList.contains(AptitudeApprovalStatus.FAILED.getCode())) {
                //有异常即异常
                vo.setCompanyAptitudeStats(CompanyAptitudeStatus.FAILED.getCode());
                vo.setCompanyAptitudeStatsText(aptitudeStatusMap.get(CompanyAptitudeStatus.FAILED.getDictCode()));
            } else if (aptitudeApprovalStatusList.contains(AptitudeApprovalStatus.WAITING.getCode())) {
                //没有异常，有待审核即为待审核
                vo.setCompanyAptitudeStats(CompanyAptitudeStatus.WAITING.getCode());
                vo.setCompanyAptitudeStatsText(aptitudeStatusMap.get(CompanyAptitudeStatus.WAITING.getDictCode()));
            } else {
                //没有异常，没有待审核，即为合规
                vo.setCompanyAptitudeStats(CompanyAptitudeStatus.SUCCEED.getCode());
                vo.setCompanyAptitudeStatsText(aptitudeStatusMap.get(CompanyAptitudeStatus.SUCCEED.getDictCode()));
            }
            vo.setStatus(0);
            // 查询异常数据
            LambdaQueryWrapper<TaskErrorBase> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(TaskErrorBase::getIsDel, DeleteStatus.ACTIVE.getCode());
            wrapper.eq(TaskErrorBase::getAppealStatus,"0");
            wrapper.eq(TaskErrorBase::getProcessStatus,"0");
            wrapper.eq(TaskErrorBase::getCompanyId, vo.getId());
            int count  = taskErrorBaseService.count(wrapper);
            if (count>0) {
                vo.setStatus(1);
            }
            // 查询企业资质统计
            vo.setAptitudeCountVo(companyAptitudeService.aptitudeCountByCompanyId(vo.getId()));
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCompanyScore() {
        // 分页查询避免内存溢出
        int page = 1;
        Page<CompanyInfo> pageInfo;
        do {
            // 使用分页查询
            pageInfo = new Page<>(page, 100);
            LambdaQueryWrapper<CompanyInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(CompanyInfo::getIsDel, DeleteStatus.ACTIVE.getCode())
                    .orderByAsc(CompanyInfo::getId);  // 按ID排序保证分页稳定

            Page<CompanyInfo> result = companyInfoMapper.selectPage(pageInfo, wrapper);
            List<CompanyInfo> list = result.getRecords();

            if (CollectionUtils.isEmpty(list)) {
                break;
            }

            // 使用并行流处理（确保getErrorScore和calculateAddScore是线程安全的）
            List<CompanyInfo> updatedList = list.parallelStream()
                    .map(this::calculateScore)
                    .collect(Collectors.toList());
            // 批量更新
            this.updateBatchById(updatedList, 100);
            // 同步企业信誉分
            for (CompanyInfo companyInfo: updatedList) {
                try {
                    CompanyInfoContext.setCompanyInfo(companyInfo);
                    companySwitchClient.updateCompanyScore(companyInfo.getId(), companyInfo.getCompanyScore());
                } finally {
                    CompanyInfoContext.removeCompanyInfo();
                }
            }
            page++;
        } while (pageInfo.hasNext());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCompanyScoreById(Long companyId) {
        CompanyInfo companyInfo = companyInfoMapper.selectById(companyId);
        if (companyInfo == null) {
            return;
        }
        // 计算企业信誉分
        calculateScore(companyInfo);
        // 批量更新
        this.updateById(companyInfo);
        // 同步企业信誉分
        try {
            CompanyInfoContext.setCompanyInfo(companyInfo);
            companySwitchClient.updateCompanyScore(companyInfo.getId(), companyInfo.getCompanyScore());
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    @Override
    public void calculationCompanyScore() {
        // 分页查询避免内存溢出
        int page = 1;
        Page<CompanyInfo> pageInfo;
        do {
            // 使用分页查询
            pageInfo = new Page<>(page, 100);
            LambdaQueryWrapper<CompanyInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(CompanyInfo::getIsDel, DeleteStatus.ACTIVE.getCode())
                    .orderByAsc(CompanyInfo::getId);  // 按ID排序保证分页稳定

            Page<CompanyInfo> result = companyInfoMapper.selectPage(pageInfo, wrapper);
            List<CompanyInfo> list = result.getRecords();

            if (CollectionUtils.isEmpty(list)) {
                break;
            }
            for (CompanyInfo companyInfo : list){
                processErrorDeduction(companyInfo);
            }
            page++;
        } while (pageInfo.hasNext());
    }

    @Override
    public R<PageResult<CompanyListRes>> selectPageCompanyList(CompanyInfoReq req) {
        CompanyListDto infoDto = new CompanyListDto();
        BeanUtil.copyProperties(req, infoDto);

        // 直接使用Stream API进行转换，避免中间变量
        List<CompanyListVo> resList =  companyInfoMapper.selectPageList(infoDto);
        PageResult<CompanyListRes> result =  PageResult.of(resList, vo -> {
                    CompanyListRes res = new CompanyListRes();
                    BeanUtil.copyProperties(vo, res);
                    AptitudeCountVo aptitudeCountVo = companyAptitudeService.aptitudeCountByCompanyId(vo.getId());
                    AptitudeCountRes countRes = new AptitudeCountRes();
                    BeanUtil.copyProperties(aptitudeCountVo, countRes);
                    res.setAptitudeCountRes(countRes);
                    res.setStatus(0);
                    // 查询异常数据
                    LambdaQueryWrapper<TaskErrorBase> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(TaskErrorBase::getIsDel, DeleteStatus.ACTIVE.getCode());
                    wrapper.eq(TaskErrorBase::getAppealStatus,"0");
                    wrapper.eq(TaskErrorBase::getProcessStatus,"0");
                    wrapper.eq(TaskErrorBase::getCompanyId, vo.getId());
                    int count  = taskErrorBaseService.count(wrapper);
                    if (count>0) {
                        vo.setStatus(1);
                    }
                    res.setCooperativeStatus(0);
                    // 查询企业合作信息
                    if (res.getCooperativeCompanyCode()!= null && res.getCooperativeCompanyCode().equals(req.getCooperativeCompanyCode())){
                        res.setCooperativeStatus(1);
                    }
                    return res;
                });
        return R.success(result);
    }

    @Override
    public boolean switchCompany(Long companyId, Boolean switchStatus) {
        CompanyInfo companyInfo = companyInfoMapper.selectById(companyId);
        if (Objects.isNull(companyInfo)) {
            throw new BusinessException("企业不存在");
        }
        QueryCarManageDto queryCarManageDto = new QueryCarManageDto();
        queryCarManageDto.setCompanyId(companyId);
        List<QueryCarManageVo> queryCarManageVos = iCarInfoService.queryCarManageList(queryCarManageDto);
        Set<String> collectVin = queryCarManageVos.stream().map(QueryCarManageVo::getCarVim).collect(Collectors.toSet());
        int collectStatus = Boolean.TRUE.equals(switchStatus) ? CompanySwitch.OPEN.getIntCode() : CompanySwitch.CLOSE.getIntCode();
        companyInfo.setCompanySwitch(collectStatus);
        int row = companyInfoMapper.updateById(companyInfo);
        if (CollectionUtils.isEmpty(collectVin)) {
            return row > 0;
        }
        iCarInfoService.setCollectStatusByVim(companyId, collectStatus, collectVin);
        try {
            CompanyInfoContext.setCompanyInfo(companyInfo);
            if (Boolean.TRUE.equals(switchStatus)) {
                R<Boolean> booleanR = companySwitchClient.companyOpen();
            } else {
                R<Boolean> booleanR = companySwitchClient.companyClose();
            }
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
        return row > 0;
    }

    @Override
    public boolean switchCompanyAll(Boolean switchStatus) {
        CompanyInfo companyInfo = new CompanyInfo();
        Wrapper<CompanyInfo> wrapper = new LambdaQueryWrapper<>();
        List<CompanyInfo> companyInfoList = companyInfoMapper.selectList(Wrappers.lambdaQuery(CompanyInfo.class)
                .eq(CompanyInfo::getIsDel, DeleteStatus.ACTIVE.getCode()));

        if (companyInfoList != null && !companyInfoList.isEmpty()) {
            for (CompanyInfo info : companyInfoList) {
                try {
                    CompanyInfoContext.setCompanyInfo(info);
                    if (Boolean.TRUE.equals(switchStatus)) {
                        iCarInfoService.setCollectStatus(info.getId(), CompanySwitch.OPEN.getIntCode());
                        R<Boolean> booleanR = companySwitchClient.companyOpen();
                        if (booleanR.isSuccess() && booleanR.getData()) {
                            companyInfo.setCompanySwitch(CompanySwitch.OPEN.getIntCode());
                        }
                    } else {
                        iCarInfoService.setCollectStatus(info.getId(), CompanySwitch.CLOSE.getIntCode());
                        R<Boolean> booleanR = companySwitchClient.companyClose();
                        if (booleanR.isSuccess() && booleanR.getData()) {
                            companyInfo.setCompanySwitch(CompanySwitch.CLOSE.getIntCode());
                        }
                    }
                } finally {
                    CompanyInfoContext.removeCompanyInfo();
                }
            }
        }
        if (Boolean.TRUE.equals(switchStatus)) {
            companyInfo.setCompanySwitch(CompanySwitch.OPEN.getIntCode());
        } else {
            companyInfo.setCompanySwitch(CompanySwitch.CLOSE.getIntCode());
        }
        int row = companyInfoMapper.update(companyInfo, wrapper);
        return row > 0;
    }

    @Override
    public R<Void> deleteByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id列表不能为空");
        }
        List<CompanyInfo> companyInfoList = new ArrayList<>();
        for (Long id : ids) {
            CompanyInfo tempitem = new CompanyInfo();
            if (null != tempitem) {
                tempitem.setId(id);
                tempitem.setIsDel(DeleteStatus.DELETED.getCode());
                companyInfoList.add(tempitem);
            }
        }
        boolean res = this.updateBatchById(companyInfoList);
        if (res) {
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }


    @Override
    public Boolean updateCompanyInfoApi(CompanyInfoReq infoReq) {

        CompanyInfo companyInfo = this.getById(infoReq.getId());
        if (Objects.isNull(companyInfo)) {
            //新增企业信息
            CompanyInfo newItem = new CompanyInfo();
            BeanUtil.copyProperties(infoReq, newItem);
            newItem.setCreateTime(LocalDateTime.now());
            int i = companyInfoMapper.insert(newItem);
            return i > 0;
        } else {
            BeanUtil.copyProperties(infoReq, companyInfo);
            companyInfo.setUpdateTime(LocalDateTime.now());
            return this.updateById(companyInfo);
        }
    }

    @Override
    public CompanyStatisticsVo companyCountStatistics(Integer year , Integer month) {

        // 获取开始时间结束时间
        LocalDateTime startTime = DateUtil.getStartOfMonth(year, month);
        LocalDateTime endTime =DateUtil.getEndOfMonth(year, month);
        return companyInfoMapper.companyCountStatistics(startTime, endTime);
    }

    @Override
    public List<CompanyStatisticsVo> companyStatistics(Integer year) {
        return companyInfoMapper.companyStatistics(year);
    }

    private LambdaQueryWrapper<CompanyInfo> getQW(QueryCompanyInfoDto queryCompanyInfoDto) {
        LambdaQueryWrapper<CompanyInfo> queryWrapper = Wrappers.lambdaQuery(CompanyInfo.class)
                .eq(StringUtils.isNotBlank(queryCompanyInfoDto.getCompanyType()), CompanyInfo::getCompanyType, queryCompanyInfoDto.getCompanyType())
                .eq(queryCompanyInfoDto.getCompanyId() != null, CompanyInfo::getId, queryCompanyInfoDto.getCompanyId())
                .eq(StringUtils.isNotBlank(queryCompanyInfoDto.getCompanyCode()), CompanyInfo::getCompanyCode, queryCompanyInfoDto.getCompanyCode())
                .eq(CompanyInfo::getIsDel, DeleteStatus.ACTIVE.getCode())
                .like(StringUtils.isNotBlank(queryCompanyInfoDto.getCompanyName()), CompanyInfo::getCompanyName, queryCompanyInfoDto.getCompanyName())
                .orderByAsc(CompanyInfo::getId);
        return queryWrapper;
    }


    @Override
    public void calculationErrorScore(TaskErrorReviewRes record, Long companyId) {
        log.info("开始计算企业异常扣分，企业ID：{}", companyId);
        CompanyInfo companyInfo = companyInfoMapper.selectById(companyId);
        Map<String, TaskErrorInfo> errorInfoMap = buildErrorInfoMap(companyInfo);
        if (errorInfoMap.isEmpty()) {
            log.debug("未查询到任何有效的错误规则配置");
            return;
        }

        // 3. 查询风险等级与罚分的映射
        Map<String, Integer> riskPenaltyMap = buildRiskPenaltyMap();
        handleSingleRecordDeduction(record, errorInfoMap, riskPenaltyMap, companyInfo);
    }

    /**
     * 处理企业异常扣分逻辑
     * @param vo 企业信息
     */
    private void processErrorDeduction(CompanyInfo vo) {
        // 1. 校验并构建基础查询参数
        CompanyInfoContext.setCompanyInfo(companyInfoMapper.selectById(1));

        try {
            // 2. 查询有效的错误规则映射 (内存中映射，提升性能)
            Map<String, TaskErrorInfo> errorInfoMap = buildErrorInfoMap(vo);
            if (errorInfoMap.isEmpty()) {
                log.debug("未查询到任何有效的错误规则配置");
                return;
            }

            // 3. 查询风险等级与罚分的映射
            Map<String, Integer> riskPenaltyMap = buildRiskPenaltyMap();

            // 4. 构建远程调用请求
            TaskErrorReviewRes queryParam = buildReviewQuery(vo);

            // 5. 调用远程服务查询待处理的错误记录
            R<PageResult<TaskErrorReviewRes>> response = reviewClientGovern.selectListPlus(queryParam);
            List<TaskErrorReviewRes> recordList = Optional.ofNullable(response.getData())
                    .map(PageResult::getList)
                    .filter(list -> !list.isEmpty())
                    .orElse(Collections.emptyList());

            // 6. 遍历记录并执行扣分
            for (TaskErrorReviewRes record : recordList) {
                handleSingleRecordDeduction(record, errorInfoMap, riskPenaltyMap, vo);
            }

        } catch (Exception e) {
            log.error("处理企业[ID:{}]异常扣分时发生错误", vo.getId(), e);
            // 根据业务需求决定是否抛出异常
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }

    /**
     * 构建错误代码 -> 错误信息的映射表
     */
    private Map<String, TaskErrorInfo> buildErrorInfoMap(CompanyInfo companyInfo) {
        TaskErrorInfo query = new TaskErrorInfo();
        query.setStatus(0); // 状态为有效
        if (Objects.equals(companyInfo.getCompanyType(), CompanyType.CAR.getCode())){
            query.setCompanyType("car");
        } else {
            query.setCompanyType("compliance");
        }
        List<TaskErrorInfo> list = iTaskErrorInfoService.selectList(query);

        return list.stream().collect(Collectors.toMap(
                TaskErrorInfo::getTaskErrorCode,
                item -> item,
                (existing, replacement) -> existing // 如果有重复key，保留第一个
        ));
    }

    /**
     * 构建风险等级 -> 罚分数值的映射表
     */
    private Map<String, Integer> buildRiskPenaltyMap() {
        Map<String, Integer> map = new HashMap<>();
        SysDictDataDto dictQuery = new SysDictDataDto();
        dictQuery.setDictType(DictTypeConstants.RiskLevel);

        List<SysDictData> dictList = iSysDictDataService.selectDictDataList(dictQuery);
        for (SysDictData data : dictList) {
            String riskLevel = data.getDictValue();
            String remark = data.getRemark();
            try {
                // 假设 remark 字段存储的是罚分的整数值
                if (org.springframework.util.StringUtils.hasText(remark)) {
                    map.put(riskLevel, Integer.parseInt(remark.trim()));
                }
            } catch (NumberFormatException e) {
                log.warn("风险等级字典数据[DictValue:{}]的备注(Remark)无法解析为整数:{}", riskLevel, remark);
            }
        }
        return map;
    }

    /**
     * 根据企业信息构建查询参数
     */
    private TaskErrorReviewRes buildReviewQuery(CompanyInfo vo) {
        TaskErrorReviewRes param = new TaskErrorReviewRes();
        param.setReviewType(vo.getCompanyType().equals(CompanyType.SERVICE.getCode()) ? 2 : 1);

        // 设置分页 (常量提取，避免魔法值)
        param.setPageSize(500);
        param.setPageNum(1);

        // 业务状态和时间范围
        param.setProcessStatus(ErrorHandleStatus.YCL.getCode());
       // param.setEndTime(DateUtil.toLocalDateTime(DateUtil.getSevenDaysAgo()));

        // 特殊条件
        if (param.getReviewType() == 2) {
            param.setServiceCompanyId(vo.getId());
        }

        return param;
    }

    /**
     * 处理单条记录的扣分逻辑
     */
    private void handleSingleRecordDeduction(TaskErrorReviewRes record,
                                             Map<String, TaskErrorInfo> errorInfoMap,
                                             Map<String, Integer> riskPenaltyMap,
                                             CompanyInfo companyInfo) {

        if (!org.springframework.util.StringUtils.hasText(record.getErrorCode())) {
            return;
        }

        // 处理同一个记录可能存在多个错误码的情况
        String[] errorCodeArray = record.getErrorCode().split(",");
        for (String code : errorCodeArray) {
            code = code.trim();
            if (!org.springframework.util.StringUtils.hasText(code)) {
                continue;
            }

            // 1. 获取该错误码的配置
            TaskErrorInfo errorInfo = errorInfoMap.get(code);
            if (errorInfo == null) {
                continue;
            }

            // 2. 获取该错误对应的风险等级的罚分
            Integer penalty = riskPenaltyMap.get(errorInfo.getTaskErrorlevel());
            if (penalty == null) {
                continue;
            }

            // 3. 执行扣分日志添加
            // 注意：这里假设 coefficientConfigService 是线程安全的
            coefficientConfigService.addErrorScoreLog(record, penalty, companyInfo, code);
        }
    }

    /**
     * 计算企业信誉分并处理预警
     * @param vo 企业信息对象
     * @return 计算后的企业信息
     */
    private CompanyInfo calculateScore(CompanyInfo vo) {
        // 1. 获取初始分值
        BigDecimal baseScore = BigDecimal.valueOf(100.0);

        // 2. 获取扣分日志
        List<CompanyScoreLog> scoreLogList = queryScoreLogsByCompany(vo.getId());

        // 如果无日志，直接赋值并返回
        if (CollectionUtils.isEmpty(scoreLogList)) {
            vo.setCompanyScore(baseScore.doubleValue());
            return vo;
        }

        // 3. 核心计算
        BigDecimal finalScore = calculateFinalScore(baseScore, scoreLogList);

        // 4. 获取日志对象 (注意判空)
        CompanyScoreLog latestLog = companyScoreLogService.getLastLogByCompanyId(vo.getId());

        // 5. 处理预警与业务（传入当前对象、计算后的分数、原始分数）
        handleWarningAndBusiness(vo, finalScore, vo.getCompanyScore(), latestLog);


        vo.setCompanyScore(finalScore.setScale(2, RoundingMode.HALF_UP).doubleValue());

        return vo;
    }

    /**
     * 处理预警通知及关联的业务操作（暂停任务/采集）
     */
    private void handleWarningAndBusiness(CompanyInfo vo, BigDecimal newScore, double oldScore, CompanyScoreLog latestLog) {
        // 场景1: 分数跌破 50
        if (shouldTriggerWarning(oldScore, 50, newScore)) {
            sendWarningNotice(vo, "通知:信誉分剩余50分，将暂停进行中的任务，请核实并处理!");

            if (latestLog != null) {
                CompanyScoreDetailsLog detailsLog = companyScoreLogService.getLastLogDetailsByLogIdId(latestLog.getId());
                if (detailsLog != null) {
                    iTaskInfoService.updateTaskStatus(
                            vo.getId(),
                            detailsLog.getTaskCode(),
                            "企业异常扣分已达50%，暂停任务采集，请处理完异常后再开启任务",
                            TaskStatusEnum.PAUSE.getStatus(),
                            SecurityUtils.getLoginUser()
                    );
                }
            }
        }
        // 场景2: 分数跌破 40
        else if (shouldTriggerWarning(oldScore, 40, newScore)) {
            sendWarningNotice(vo, "通知:信誉分剩余40分，将暂停进行中的任务，请核实并处理!");

            // 暂停车辆采集 (使用 try-finally 确保上下文清理)
            if (latestLog != null) {
                try {
                    CompanyInfoContext.setCompanyInfo(vo);
                    carListClient.setCollectStatusByGov(YesOrNoStatus.NO.getCode(), latestLog.getBusinessCode());
                } finally {
                    CompanyInfoContext.removeCompanyInfo();
                }
            }
        }
    }

    /**
     * 判断是否触发预警：原分数高于阈值，新分数低于阈值
     */
    private boolean shouldTriggerWarning(double originalScore, int threshold, BigDecimal newScore) {
        return originalScore > threshold && newScore.compareTo(BigDecimal.valueOf(threshold)) < 0;
    }

    /**
     * 限制分数在 0-100 范围内
     */
    private BigDecimal limitScoreRange(BigDecimal score) {
        if (score == null) {
            return BigDecimal.ZERO;
        }
        // 先确保不低于0
        BigDecimal temp = score.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : score;
        // 再确保不高于100
        return temp.compareTo(BigDecimal.valueOf(100)) > 0 ? BigDecimal.valueOf(100) : temp;
    }

    /**
     * 查询特定企业的有效积分日志
     */
    private List<CompanyScoreLog> queryScoreLogsByCompany(Long companyId) {
        CompanyScoreLog queryParam = new CompanyScoreLog();
        queryParam.setCompanyId(companyId);
        return companyScoreLogService.list(Wrappers.lambdaQuery(CompanyScoreLog.class)
                .eq(companyId != null, CompanyScoreLog::getCompanyId, companyId)
                .eq(CompanyScoreLog::getIsDel, DeleteStatus.ACTIVE.getCode())
                .orderByAsc(CompanyScoreLog::getId)
        );
    }

    /**
     * 核心计算逻辑：遍历日志计算最终分数
     */
    private BigDecimal calculateFinalScore(BigDecimal baseScore, List<CompanyScoreLog> logList) {
        // 1. 初始分数也进行一次范围限制和精度处理，保证起点合规
        BigDecimal result = limitScoreRange(baseScore);

        // 2. 空值保护
        if (logList == null || logList.isEmpty()) {
            return result;
        }

        for (CompanyScoreLog log : logList) {
            // 跳过无效日志
            if (log == null || log.getFinalScore() == null) {
                continue;
            }

            BigDecimal logScore = BigDecimal.valueOf(log.getFinalScore());

            try {
                if (Objects.equals(log.getScoreType(), ScoreType.ADD.getCode())) {
                    result = result.add(logScore);
                } else if (Objects.equals(log.getScoreType(), ScoreType.DEDUCT.getCode()))  {
                    result = result.subtract(logScore);
                }
                // 如果有其他类型（如 RESET），可以在这里 else if 处理

            } catch (Exception e) {
                // 防止极端情况下的计算错误（如数值溢出）导致程序中断
                // 可以选择打印日志或忽略该条记录
                continue;
            }

            // 3. ⭐ 核心逻辑：每次加减运算后，立即限制范围并处理精度
            // 这样确保了下一次计算的基数永远是合规的 [0, 100]
            result = limitScoreRange(result);
        }

        return result;
    }

    /**
     * 发送预警通知
     */
    private void sendWarningNotice(CompanyInfo vo, String content) {
        try {
            CompanyInfoContext.setCompanyInfo(vo);
            AnnouncementNoticeReq noticeReq = new AnnouncementNoticeReq();
            noticeReq.setCompanyId(vo.getId().toString());
            noticeReq.setTitle("审查预警紧急整改通知");
            noticeReq.setContent(content);
            noticeReq.setPublishTime(LocalDateTime.now());
            noticeReq.setType(2);

            // 调用通知服务
            noticeCompanyClient.noticeCompany(noticeReq);

            log.info("已发送低分预警通知给企业: {}", vo.getCompanyName());

        } catch (Exception e) {
            // 建议：不要让通知失败导致主业务中断，但需要记录错误日志
            log.error("发送预警通知失败，企业ID: {}", vo.getId(), e);
        } finally {
            CompanyInfoContext.removeCompanyInfo();
        }
    }
}
