package io.boot.fast.services.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.res.TaskErrorReviewRes;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.utils.DateUtil;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.dao.domain.dto.CompanyScaleCoefficientDto;
import io.boot.fast.dao.domain.dto.CompanyScoreLogDto;
import io.boot.fast.dao.domain.dto.QueryCompanyInfoDto;
import io.boot.fast.dao.domain.dto.SysDictDataDto;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.mapper.CompanyCoefficientConfigMapper;
import io.boot.fast.dao.mapper.CompanyScoreDetailsLogMapper;
import io.boot.fast.dao.mapper.CompanyScoreLogMapper;
import io.boot.fast.dao.mapper.TaskRunCarInfoMapper;
import io.boot.fast.services.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CompanyCoefficientConfigServiceImpl extends ServiceImpl<CompanyCoefficientConfigMapper, CompanyCoefficientConfig> implements ICompanyCoefficientConfigService {
    @Autowired
    private CompanyCoefficientConfigMapper coefficientConfigMapper;
    @Autowired
    private ICompanyScaleCoefficientService scaleCoefficientService;
    @Autowired
    private TaskRunCarInfoMapper taskRunCarInfoMapper;
    @Autowired
    private ICompanyInfoService companyInfoService;
    @Autowired
    private CompanyScoreLogMapper companyScoreLogMapper;
    @Autowired
    private CompanyScoreDetailsLogMapper scoreDetailsLogMapper;
    @Autowired
    private ISysDictDataService iSysDictDataService;
    @Resource
    private ITaskErrorInfoService iTaskErrorInfoService;

    @Override
    public List<CompanyCoefficientConfig> selectList(CompanyCoefficientConfig coefficientConfig) {
        return coefficientConfigMapper.selectList(getQW(coefficientConfig));
    }

    @Override
    public CompanyCoefficientConfig details() {
        return coefficientConfigMapper.selectOne(Wrappers.<CompanyCoefficientConfig>lambdaQuery()
                .eq(CompanyCoefficientConfig::getIsDel, DeleteStatus.ACTIVE.getCode()).last(" limit 1"));
    }

    @Override
    public R<Boolean> insert(CompanyCoefficientConfig CompanyCoefficientConfig) {
        int res = coefficientConfigMapper.insert(CompanyCoefficientConfig);
        if (res>0) {
            return R.success(true);
        }else {
            return R.success(false);
        }
    }

    @Override
    public R<Boolean> update(CompanyCoefficientConfig CompanyCoefficientConfig) {
        int res = coefficientConfigMapper.updateById(CompanyCoefficientConfig);
        if (res>0) {
            return R.success(true);
        }else {
            return R.success(false);
        }
    }

    /**
     * 计算企业规模系数
     *
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void calculateCoefficient() {
        // 1. 获取配置
        CompanyCoefficientConfig config = coefficientConfigMapper.selectOne(
                Wrappers.<CompanyCoefficientConfig>lambdaQuery()
                        .eq(CompanyCoefficientConfig::getIsDel, DeleteStatus.ACTIVE.getCode())
                        .last("LIMIT 1")
        );
        if (config == null) {
            return;
        }

        // 2. 获取上月车辆活跃数
        Integer carNum = taskRunCarInfoMapper.statisticsLastMonthCarCount();
        if (carNum == null) carNum = 0;
        // 3. 计算系数值 (使用 BigDecimal 避免浮点数精度问题)
        BigDecimal coefficientValue = calculateCoefficientValue(config, carNum);

        // 4. 获取当前年月 (上个月)
        String lastYearMonth = DateUtil.getLastYearMonth();

        // 5. 查询企业列表
        QueryCompanyInfoDto dto = new QueryCompanyInfoDto();
        dto.setCompanyType(CompanyType.CAR.getCode());
        List<CompanyInfo> companyList = companyInfoService.queryCompanyList(dto);
        if (companyList.isEmpty()) {
            return;
        }

        // 6. 核心优化：删除旧数据 (比 UPDATE 更快，且避免全表更新锁表)
        // 假设 yearMonth 是区分每月数据的关键字段
        deleteOldData(lastYearMonth);
        // 7. 批量组装新数据
        List<CompanyScaleCoefficient> coefficientList = buildCoefficientList(
                companyList, coefficientValue, carNum, lastYearMonth);

        // 8. 批量插入
       scaleCoefficientService.saveBatch(coefficientList);
    }

    private void deleteOldData(String yearMonth) {
        // 直接删除上个月的数据，比 UPDATE is_del=1 更高效
        scaleCoefficientService.remove(
                Wrappers.<CompanyScaleCoefficient>lambdaQuery()
                        .eq(CompanyScaleCoefficient::getYearMonth, yearMonth)
        );
    }

    private List<CompanyScaleCoefficient> buildCoefficientList(
            List<CompanyInfo> companyList,
            BigDecimal coefficientValue,
            Integer carNum,
            String yearMonth) {

        return companyList.stream().map(company -> {
            CompanyScaleCoefficient entity = new CompanyScaleCoefficient();
            entity.setCompanyId(company.getId());
            entity.setCompanyName(company.getCompanyName());
            entity.setCompanyCode(company.getCompanyCode());
            entity.setScaleCoefficient(coefficientValue.doubleValue()); // 如果数据库是 double 类型
            entity.setLastMonthCarNum(carNum);
            entity.setYearMonth(yearMonth);
            entity.setCreateTime(LocalDateTime.now());
            entity.setCreator("admin");
            return entity;
        }).collect(Collectors.toList());
    }

    // 计算规模系数值
    private BigDecimal calculateCoefficientValue(CompanyCoefficientConfig config, Integer carNum) {
        // 防止除以0或 log(0)
        double logBase = Math.log10(carNum + config.getBufferConstant());
        if (Double.isInfinite(logBase) || Double.isNaN(logBase) || logBase == 0) {
            return BigDecimal.ZERO;
        }

        double rawValue = config.getBenchmarkValue() / logBase;

        // 使用 BigDecimal 进行范围限制
        BigDecimal value = BigDecimal.valueOf(Math.round(rawValue * 100.0) / 100.0);
        BigDecimal min = BigDecimal.valueOf(config.getScaleCoefficientMin());
        BigDecimal max = BigDecimal.valueOf(config.getScaleCoefficientMax());

        // 限制在 min 和 max 之间
        return value.max(min).min(max);
    }


    /**
     * 添加企业异常扣分日志
     * @param reviewRes 评审结果对象
     * @param penalty 基础罚分
     * @param companyInfo 企业信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addErrorScoreLog(TaskErrorReviewRes reviewRes, Integer penalty, CompanyInfo companyInfo, String errorCode) {
        // 1. 获取规模系数配置 (如果没有配置，直接结束)
        CompanyCoefficientConfig config = coefficientConfigMapper.selectOne(
                Wrappers.<CompanyCoefficientConfig>lambdaQuery()
                        .eq(CompanyCoefficientConfig::getIsDel, DeleteStatus.ACTIVE.getCode())
                        .last("LIMIT 1")
        );
        if (config == null) {
            log.warn("未找到有效的规模系数配置，跳过扣分处理");
            return;
        }
        BigDecimal finalScore;
        BigDecimal scaleCoefficient = new BigDecimal(0);
        // 2. 获取企业当月的规模系数
        List<CompanyScaleCoefficient> coefficientList = getCompanyScaleCoefficient(companyInfo);
        if (!CollectionUtils.isEmpty(coefficientList)) {
            // 取第一个系数 (假设查询逻辑保证了唯一性)
            scaleCoefficient = BigDecimal.valueOf(coefficientList.get(0).getScaleCoefficient());
            // 计算最终扣分 = 基础罚分 * 规模系数
            finalScore = scaleCoefficient.multiply(BigDecimal.valueOf(penalty)).setScale(2, RoundingMode.HALF_UP);
        }else {
            finalScore = BigDecimal.valueOf(penalty).setScale(2, RoundingMode.HALF_UP);
        }

        // 3. 查询该异常是否已存在 (根据 业务编码(VIN) + 错误码 唯一确定)
        CompanyScoreLog existingLog = companyScoreLogMapper.selectOne(
                Wrappers.<CompanyScoreLog>lambdaQuery()
                        .eq(CompanyScoreLog::getIsDel, DeleteStatus.ACTIVE.getCode())
                        .eq(CompanyScoreLog::getTaskErrorCode, errorCode)
                        .eq(CompanyScoreLog::getCompanyId, companyInfo.getId())
                        //.eq(CompanyScoreLog::getBusinessCode, reviewRes.getVin())
                        .eq(CompanyScoreLog::getBusinessType, FlowBusinessTypeEnum.QYTESKERROREVIEW.getDictCode())
                        .orderByAsc(CompanyScoreLog::getId)
                        .last("LIMIT 1")
        );

        if (existingLog != null) {
            Integer existingCount = companyScoreLogMapper.countTotalNum(companyInfo.getId(),
                    FlowBusinessTypeEnum.QYTESKERROREVIEW.getDictCode(), errorCode);
            // 3. 计算衰减系数后的分数
            // 注意：existingCount 是已有的次数。如果是第一次违规，existingCount=0，不打折。
            // 从第二次违规开始 (existingCount >= 1)，应用衰减公式
            BigDecimal adjustedFinalScore;
            // 类型为企业才计算衰减系数
            if (Objects.equals(companyInfo.getCompanyType(), CompanyType.CAR.getDictCode())) {
                // 获取基础权重和初始权重
                BigDecimal basicWeight = BigDecimal.valueOf(config.getBasicWeight());
                BigDecimal initialWeight = BigDecimal.valueOf(config.getInitialWeight());
                double attenuationFactor = config.getAttenuationFactor(); // 衰减因子，如 0.8

                // 计算衰减因子的 N 次方 (N = existingCount，即之前违规的次数)
                // 例如：第2次违规：0.8^1, 第3次违规：0.8^2
                double factorPower = Math.pow(attenuationFactor, existingCount);

                // 计算综合系数: initialWeight * factorPower + basicWeight
                // 例如：初始权值 0.5，衰减因子 0.8，基础权值 0.2
                // 第二次违规系数 = 0.5 * (0.8^1) + 0.2
                double coefficient = initialWeight.doubleValue() * factorPower + basicWeight.doubleValue();

                // 计算最终扣分 = 原始扣分 * 衰减系数
                // 注意：这里是对 finalScore 进行缩放，保留2位小数，四舍五入
                adjustedFinalScore = finalScore.multiply(BigDecimal.valueOf(coefficient))
                        .setScale(2, RoundingMode.HALF_UP);
            }else {
                adjustedFinalScore = BigDecimal.valueOf(penalty)
                        .setScale(2, RoundingMode.HALF_UP);
            }

            // --- 场景 A: 非首次扣分 ---
            handleRepeatPenalty(existingLog, reviewRes, companyInfo, scaleCoefficient, adjustedFinalScore, config, BigDecimal.valueOf(penalty), errorCode);
        } else {
            // --- 场景 B: 首次扣分 ---
            handleFirstPenalty(reviewRes, penalty, companyInfo, scaleCoefficient, finalScore, errorCode);
        }

        // 更新企业信誉分
        companyInfoService.updateCompanyScoreById(companyInfo.getId());
    }

    /**
     * 处理非首次扣分逻辑
     */
    /**
     * 处理非首次扣分逻辑（含衰减系数计算）
     */
    private void handleRepeatPenalty(CompanyScoreLog scoreLog, TaskErrorReviewRes reviewRes, CompanyInfo companyInfo,
                                     BigDecimal scaleCoefficient, BigDecimal finalScore, CompanyCoefficientConfig config,
                                     BigDecimal penalty, String errorCode) {

        // 1. 安全校验
        if (config == null) {
            log.warn("衰减系数配置为空，跳过衰减计算");
            // 即使配置为空，也要继续插入日志
        }

        // 2. 查询该车辆在该主日志下的违规次数 (包含本次即将插入的，所以逻辑上是“第几次”)
        // 注意：这里查询的是详情表中已存在的记录数，不包含本次即将插入的这条
        Integer existingCount = scoreDetailsLogMapper.selectCount(
                Wrappers.<CompanyScoreDetailsLog>lambdaQuery()
                        .eq(CompanyScoreDetailsLog::getIsDel, DeleteStatus.ACTIVE.getCode())
                        .eq(CompanyScoreDetailsLog::getCompanyId, companyInfo.getId())
                        .eq(CompanyScoreDetailsLog::getTaskErrorCode, errorCode)
                        .eq(CompanyScoreDetailsLog::getCarVim, reviewRes.getVin())
        );
        CompanyScoreDetailsLog detail = buildBaseDetailLog(reviewRes, companyInfo, scaleCoefficient, finalScore);
        // 如果是同一车辆只增加次数跟详情，不扣分
        if (existingCount != null && existingCount > 0) {
            // 4. 更新主日志计数
            // 注意：这里的 count 通常是指总次数，所以要 +1
            scoreLog.setCount(scoreLog.getCount() + 1);
            scoreLog.setUpdateTime(LocalDateTime.now());
            companyScoreLogMapper.updateById(scoreLog);
            detail.setCompanyScoreLogId(scoreLog.getId());
        }else {
            CompanyScoreLog newLog = new CompanyScoreLog();
            CompanyScoreLogDto dto = new CompanyScoreLogDto();
            // 复用通用属性设置
            copyCommonLogProperties(dto, errorCode, reviewRes.getErrorText(), companyInfo, scaleCoefficient, finalScore);
            BeanUtils.copyProperties(dto, newLog);
            // 首次扣分特有属性
            newLog.setScore(penalty.doubleValue()); // 基础分
            newLog.setBusinessType(FlowBusinessTypeEnum.QYTESKERROREVIEW.getDictCode());
            newLog.setBusinessCode(reviewRes.getVin());
            newLog.setStatus(0);
            newLog.setCount(1);
            newLog.setTaskErrorCode(errorCode);
            newLog.setScoreType(ScoreType.DEDUCT.getCode()); // 分值类型
            companyScoreLogMapper.insert(newLog);
            detail.setCompanyScoreLogId(newLog.getId());
        }

        // 5. 插入详情日志
        detail.setTaskErrorCode(errorCode);
        scoreDetailsLogMapper.insert(detail);
    }

    /**
     * 处理首次扣分逻辑
     */
    private void handleFirstPenalty(TaskErrorReviewRes reviewRes, Integer penalty, CompanyInfo companyInfo,
                                    BigDecimal scaleCoefficient, BigDecimal finalScore, String errorCode) {
        // 1. 构建并插入主日志
        CompanyScoreLog newLog = new CompanyScoreLog();
        CompanyScoreLogDto dto = new CompanyScoreLogDto();
        // 复用通用属性设置
        copyCommonLogProperties(dto, reviewRes.getErrorCode(),reviewRes.getErrorText(), companyInfo, scaleCoefficient, finalScore);
        BeanUtils.copyProperties(dto, newLog);
        // 首次扣分特有属性
        newLog.setScore(penalty.doubleValue()); // 基础分
        newLog.setBusinessType(FlowBusinessTypeEnum.QYTESKERROREVIEW.getDictCode());
        newLog.setBusinessCode(reviewRes.getVin());
        newLog.setStatus(0);
        newLog.setCount(1);
        newLog.setTaskErrorCode(errorCode);
        newLog.setScoreType(ScoreType.DEDUCT.getCode()); // 分值类型
        companyScoreLogMapper.insert(newLog);

        // 2. 构建详情日志
        CompanyScoreDetailsLog detail = buildBaseDetailLog(reviewRes, companyInfo, scaleCoefficient, finalScore);
        detail.setCompanyScoreLogId(newLog.getId());
        detail.setTaskErrorCode(errorCode);
        scoreDetailsLogMapper.insert(detail);
    }

    /**
     * 构建通用的详情日志对象 (消除重复set代码)
     */
    private CompanyScoreDetailsLog buildBaseDetailLog(TaskErrorReviewRes reviewRes, CompanyInfo companyInfo,
                                                      BigDecimal scaleCoefficient, BigDecimal finalScore) {
        CompanyScoreDetailsLog detail = new CompanyScoreDetailsLog();
        CompanyScoreLogDto dto = new CompanyScoreLogDto();
        // 复用通用属性设置
        copyCommonLogProperties(dto, reviewRes.getErrorCode(), reviewRes.getErrorText(), companyInfo, scaleCoefficient, finalScore);
        BeanUtils.copyProperties(dto, detail);
        // 详情特有属性
        detail.setTaskCode(reviewRes.getTaskCode());
        detail.setCarVim(reviewRes.getVin());
        detail.setExceptionCode(reviewRes.getExceptionCode());
        detail.setTaskSonCode(reviewRes.getTaskSonCode());
        detail.setStatus(0);

        return detail;
    }

    /**
     * 抽取公共属性设置 (适用于主表和详情表的共有字段)
     */
    private void copyCommonLogProperties(CompanyScoreLogDto entity,
                                         String errorCode,String errorText, CompanyInfo companyInfo,
                                         BigDecimal scaleCoefficient, BigDecimal finalScore) {
        entity.setCompanyName(companyInfo.getCompanyName());
        entity.setCompanyId(companyInfo.getId());
        entity.setCompanyCode(companyInfo.getCompanyCode());
        entity.setCompanyType(companyInfo.getCompanyType());

        entity.setTaskErrorCode(errorCode);
        entity.setTaskErrorText(errorText);

        entity.setScaleCoefficient(scaleCoefficient.doubleValue());
        entity.setFinalScore(finalScore.doubleValue());
        LocalDateTime now = LocalDateTime.now();
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
    }

    /**
     * 查询企业规模系数 (提取为独立方法，提高可读性)
     */
    private List<CompanyScaleCoefficient> getCompanyScaleCoefficient(CompanyInfo companyInfo) {
        CompanyScaleCoefficientDto dto = new CompanyScaleCoefficientDto();
        dto.setCompanyId(companyInfo.getId());
        dto.setYearMonth(DateUtil.getLastYearMonth());
        return scaleCoefficientService.selectList(dto);
    }

    /**
     * 企业规模系数配置查询
     *
     * @param coefficientConfig
     * @return
     */
    private LambdaQueryWrapper<CompanyCoefficientConfig> getQW(CompanyCoefficientConfig coefficientConfig) {
        if (coefficientConfig == null) {
            coefficientConfig = new CompanyCoefficientConfig();
        }
        return Wrappers.lambdaQuery(CompanyCoefficientConfig.class)
                .eq(coefficientConfig.getId() != null, CompanyCoefficientConfig::getId, coefficientConfig.getId())
                .eq(CompanyCoefficientConfig::getIsDel, DeleteStatus.ACTIVE.getCode())
                .orderByDesc(CompanyCoefficientConfig::getId);
    }

    // 计算加分规则
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void calculateAddScore(Long companyId,String businessType, String businessCode) {
        log.info("开始计算企业加分，企业id：{}，业务类型：{}，业务code：{}", companyId ,businessType, businessCode);
        // 查询企业信息
        CompanyInfo companyInfo = companyInfoService.getById(companyId);
        if (companyInfo == null) {
            return;
        }

        // 3. 预加载异常配置数据（移出循环）
        TaskErrorInfo errorInfoQuery = new TaskErrorInfo();
        errorInfoQuery.setStatus(0);
        if (Objects.equals(companyInfo.getCompanyType(), CompanyType.CAR.getCode())){
            errorInfoQuery.setCompanyType("car");
        } else {
            errorInfoQuery.setCompanyType("compliance");
        }

        List<TaskErrorInfo> errorList = iTaskErrorInfoService.selectList(errorInfoQuery);

        // 构建业务类型->错误等级的映射（避免嵌套循环）
        Map<String, String> businessTypeToLevelMap = errorList.stream()
                .collect(Collectors.toMap(
                        TaskErrorInfo::getTaskErrorCode,
                        TaskErrorInfo::getTaskErrorlevel,
                        (existing, replacement) -> existing)); // 如有重复取先出现的值

        // 4. 获取合规等级字典（延迟加载）
        Map<String, Integer> complianceLevelMap = getComplianceLevelMap();
        if (complianceLevelMap.isEmpty()) {
            return;
        }

        String level = businessTypeToLevelMap.get(businessType);
        if (StringUtils.isBlank(level)) {
            log.error("未找到加分配置信息");
            return;
        }
        // 5. 计算加分（使用流式处理避免嵌套循环）
        int score = complianceLevelMap.get(String.valueOf(level));

        // 3. 查询该异常是否已存在 (根据  错误码 唯一确定)
        CompanyScoreLog existingLog = companyScoreLogMapper.selectOne(
                Wrappers.<CompanyScoreLog>lambdaQuery()
                        .eq(CompanyScoreLog::getIsDel, DeleteStatus.ACTIVE.getCode())
                        .eq(CompanyScoreLog::getTaskErrorCode, businessType)
                        .eq(CompanyScoreLog::getCompanyId, companyInfo.getId())
                        .eq(CompanyScoreLog::getBusinessType, businessType)
                        .eq(CompanyScoreLog::getBusinessCode, businessCode)
                        .orderByAsc(CompanyScoreLog::getId)
                        .last("LIMIT 1")
        );
        if (existingLog != null) {
            return;
        }
        // 6.添加加分日志
        handleAddPenalty(businessType, businessCode, companyInfo, score);

        // 7.更新企业信誉分
        companyInfoService.updateCompanyScoreById(companyInfo.getId());
    }

    /**
     * 处理加分逻辑
     */
    private void handleAddPenalty(String businessType, String businessCode, CompanyInfo companyInfo,
                                    int score) {
        // 1. 构建并插入主日志
        CompanyScoreLog newLog = new CompanyScoreLog();
        CompanyScoreLogDto dto = new CompanyScoreLogDto();
        // 复用通用属性设置
        copyCommonLogProperties(dto, businessType, businessCode, companyInfo, new BigDecimal(0), new BigDecimal(score));
        BeanUtils.copyProperties(dto, newLog);
        // 首次扣分特有属性
        newLog.setScore((double) score); // 基础分
        newLog.setBusinessType(businessType);
        newLog.setBusinessCode(businessCode);
        newLog.setStatus(0);
        newLog.setCount(1);
        newLog.setScoreType(ScoreType.ADD.getCode()); // 分值类型
        companyScoreLogMapper.insert(newLog);

        // 2. 构建详情日志
        CompanyScoreDetailsLog detail = new CompanyScoreDetailsLog();
        // 复用通用属性设置
        copyCommonLogProperties(dto, businessType, businessCode, companyInfo, new BigDecimal(0), new BigDecimal(score));
        BeanUtils.copyProperties(dto, detail);
        // 详情特有属性
        detail.setTaskCode(null);
        detail.setCarVim(null);
        detail.setExceptionCode(null);
        detail.setTaskSonCode(null);
        detail.setStatus(0);
        detail.setCompanyScoreLogId(newLog.getId());
        scoreDetailsLogMapper.insert(detail);
    }

    // 获取合规等级字典映射
    private Map<String, Integer> getComplianceLevelMap() {
        SysDictDataDto dictQuery = new SysDictDataDto();
        // 暂时先用风险等级
        // dictQuery.setDictType(DictTypeConstants.ComplianceLevel);
        dictQuery.setDictType(DictTypeConstants.RiskLevel);
        List<SysDictData> dictDataList = iSysDictDataService.selectDictDataList(dictQuery);

        Map<String, Integer> map = new HashMap<>();
        for (SysDictData data : dictDataList) {
            try {
                map.put(data.getDictValue(), Integer.parseInt(data.getRemark()));
            } catch (NumberFormatException e) {
                log.error("Invalid remark value for compliance level: {}", data.getRemark());
            }
        }
        return map;
    }
}




