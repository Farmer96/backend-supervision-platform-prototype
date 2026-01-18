package io.boot.fast.services.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.CompanyRegisterResult;
import io.boot.fast.api.government.model.req.CompanyInfoReq;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.ChineseInitialsUtil;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.sign.DigestUtils;
import io.boot.fast.common.utils.uuid.UUID;
import io.boot.fast.dao.domain.dto.CompanyListDto;
import io.boot.fast.dao.domain.dto.QueryCarManageDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.SysUser;
import io.boot.fast.dao.domain.entity.TaskErrorBase;
import io.boot.fast.dao.domain.entity.TaskErrorInfo;
import io.boot.fast.dao.domain.vo.CompanyListVo;
import io.boot.fast.dao.domain.vo.QueryCarManageVo;
import io.boot.fast.dao.mapper.CarManageMapper;
import io.boot.fast.dao.mapper.CompanyInfoMapper;
import io.boot.fast.dao.mapper.SysUserCompanyMapper;
import io.boot.fast.dao.repository.CompanyInfoRepository;
import io.boot.fast.services.facade.SupervisionFacade;
import io.boot.fast.services.feign.client.CompanyInfoClient;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.helper.SecurityUtils;
import io.boot.fast.services.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static io.boot.fast.services.helper.SecurityUtils.getUserId;
import static io.boot.fast.services.helper.SecurityUtils.getUsername;

/**
 * @author qq
 */
@Service
public class CompanyInfoServiceImpl extends ServiceImpl<CompanyInfoMapper, CompanyInfo> implements ICompanyInfoService {

    @Resource
    private CompanyInfoMapper companyInfoMapper;

    @Resource
    private CompanyInfoRepository companyInfoRepository;

    @Resource
    private CarManageMapper carManageMapper;

    @Resource
    private ICarInfoService iCarInfoService;

    @Resource
    private ICompanyAptitudeService companyAptitudeService;

    @Resource
    private ITaskErrorInfoService iTaskErrorInfoService;

    @Resource
    private ITaskErrorBaseService taskErrorBaseService;

    @Autowired
    private Environment environment;

    @Resource
    private CompanyInfoClient companyInfoClient;

    @Resource
    private SysUserCompanyMapper userCompanyMapper;

    @Resource
    private ISysUserService sysUserService;

    @Autowired
    private ISysConfigService configService;

    @Resource
    private ITaskRunCarInfoService taskRunCarInfoService;

    @Override
    public CompanyInfo getCompanyInfo() {
        List<CompanyInfo> list = this.list();
        if (CollectionUtils.isEmpty(list)) {
            throw new BusinessException("请先注册企业");
        }
        return list.get(0);
    }

    @Override
    public boolean updateCompanyScore(Long companyId, Double score) {
        CompanyInfo companyInfo = new CompanyInfo();
        companyInfo.setId(companyId);
        companyInfo.setCompanyScore(score);
        int i = companyInfoMapper.updateById(companyInfo);
        return i > 0;
    }

    @Override
    @Transactional
    public CompanyRegisterResult register(CompanyInfo companyInfo) {
        if (selectByName(companyInfo.getCompanyName()) != null) {
            throw new BusinessException("企业名称已注册");
        }
        // 判断企业编码是否已存在
        if (selectByCode(companyInfo.getCompanyCode()) != null) {
            throw new BusinessException("企业编码已注册");
        }
        companyInfo.setAccessKey(UUID.fastUUID().toString(true));
        companyInfo.setAccessSecret(DigestUtils.sha256DigestAsHex(UUID.fastUUID().toString()));

        companyInfo.setCompanyScore((double) 100);
        companyInfo.setCompanyUrl(environment.getProperty("company.url"));
        companyInfo.setCompanyStats(String.valueOf(ComplianceStatus.ZC.getCode()));
        companyInfo.setStatus(0);
        companyInfo.setCompanyType(CompanyType.SERVICE.getCode());
        CompanyInfo db = companyInfoRepository.save(companyInfo);
        if (db.getId() != null) {
            // 新增用户信息
            SysUser user = new SysUser();
            user.setUserName(ChineseInitialsUtil.getInitials(db.getCompanyName()).toLowerCase()+"Admin");
            // 新建合作商角色默认为2 合作商
            user.setCreator(getUsername());
            user.setCreatorId(getUserId());
            user.setNickName(db.getCompanyName());
            user.setCreateTime(LocalDateTime.now());
            user.setRoleId(2L);
            user.setRoleIds(new Long[]{2L});
            user.setCompanyId(db.getId());
            user.setPassword(SecurityUtils.encryptPassword(configService.selectConfigByKey("sys.user.initPassword")));
            sysUserService.insertUser(user);
            // 同步数据到政府端
            companyInfoClient.updateCompanyInfoApi(BeanUtil.toBean(companyInfo, CompanyInfoReq.class));
        }

        CompanyRegisterResult result = new CompanyRegisterResult();
        result.setCompanyId(db.getId());
        result.setCompanyName(db.getCompanyName());
        result.setCompanyCode(db.getCompanyCode());
        result.setAccessKey(db.getAccessKey());
        result.setAccessSecret(db.getAccessSecret());
        return result;
    }

    @Override
    public boolean update(CompanyInfo companyInfo) {
        CompanyInfo info = companyInfoMapper.selectById(companyInfo.getId());
        if (info == null) {
            throw new BusinessException("企业信息不存在");
        }
        if (this.updateById(companyInfo)){ //更新企业信息成功后往政府端推送更新数据
            try {
                companyInfoClient.updateCompanyInfoApi(BeanUtil.toBean(companyInfo, CompanyInfoReq.class));
            } catch (Exception e) {
                return false;
            }
        }

        return true;
    }

    @Override
    public CompanyInfo selectByName(String companyName) {
        LambdaQueryWrapper<CompanyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.isNotNull(companyName), CompanyInfo::getCompanyName, companyName);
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
    public CompanyInfo detailsById(Long companyId) {
        return companyInfoMapper.selectById(companyId);
    }

    @Override
    public void initCompanyInfo(CompanyInfo companyInfo) {
        companyInfoMapper.insert(companyInfo);
    }

    @Override
    public boolean switchCompany(boolean switchStatus) {
        CompanyInfo companyInfo = getCompanyInfo();
        companyInfo.setCompanySwitch(switchStatus ? CompanySwitch.OPEN.getIntCode() : CompanySwitch.CLOSE.getIntCode());
        int i = companyInfoMapper.updateById(companyInfo);
        QueryCarManageDto queryCarManageDto = new QueryCarManageDto();
        List<QueryCarManageVo> queryCarManageVos = carManageMapper.queryCarManageList(queryCarManageDto);
        Set<String> collectVin = queryCarManageVos.stream().map(QueryCarManageVo::getCarVim).collect(Collectors.toSet());
        iCarInfoService.setCollectStatusByGov(collectVin,switchStatus ? CompanySwitch.OPEN.getIntCode() : CompanySwitch.CLOSE.getIntCode());
        return i > 0;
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

            // 查询企业资质统计
            vo.setAptitudeCountVo(companyAptitudeService.aptitudeCountByCompanyId(vo.getId()));

            // 获取企业信用分 已定时任务同步计算信誉分
            // 查询采集日志异常数据

            Integer errorCount = taskRunCarInfoService.getErrorCount();
            if (errorCount == null || errorCount == 0) {
                vo.setStatus(0);
            } else {
                vo.setStatus(1);
            }
            vo.setErrorNumber(errorCount);
        }
        return list;
    }

    // 计算企业信用分
    private void GetErrorScore(CompanyListVo vo, Long companyId)
    {
        double errorCount = 100;
        TaskErrorBase query = new TaskErrorBase();
        query.setStatus("0");
        query.setAppealStatus("0");
        query.setCompanyId(companyId);
        TaskErrorInfo query1 = new TaskErrorInfo();
        query1.setStatus(0);
        List<TaskErrorInfo> errorlist = iTaskErrorInfoService.selectList(query1);
        if(null != errorlist && errorlist.size() >1) {
            Map<String,TaskErrorInfo> tmpMap = new HashMap<>();
            for(TaskErrorInfo item : errorlist)
            {
                tmpMap.put(item.getTaskErrorCode(), item);
            }
            List<TaskErrorBase> tmpList = taskErrorBaseService.selectList(query);
            for(TaskErrorBase item : tmpList)
            {
                String errorCode = item.getTaskErrorCode();
                if(null == errorCode) continue;
                String[] fruits = errorCode.split(",");
                if(null != fruits)
                {
                    for(String str : fruits)
                    {
                        TaskErrorInfo finditem = tmpMap.get(str);
                        if( null == finditem) continue;
                        errorCount -= finditem.getTaskErrorCount();
                    }
                }
                else
                {
                    TaskErrorInfo finditem = tmpMap.get(errorCode);
                    if( null == finditem) continue;
                    errorCount -= finditem.getTaskErrorCount();
                }
            }
        }
        Double tempvalue = BigDecimal.valueOf(errorCount).setScale(2, RoundingMode.HALF_UP).doubleValue();
        vo.setCompanyScore(tempvalue);
    }
}
