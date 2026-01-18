package io.boot.fast.services.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.boot.fast.api.government.model.CompanyRegisterResult;
import io.boot.fast.api.government.model.req.CompanyInfoReq;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.*;
import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.ChineseInitialsUtil;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.sign.DigestUtils;
import io.boot.fast.common.utils.uuid.UUID;
import io.boot.fast.dao.domain.dto.CompanyListDto;
import io.boot.fast.dao.domain.dto.QueryCompanyInfoDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.SysUser;
import io.boot.fast.dao.domain.entity.SysUserCompany;
import io.boot.fast.dao.domain.vo.CompanyListVo;
import io.boot.fast.dao.domain.vo.CompanyOverviewVo;
import io.boot.fast.dao.mapper.CompanyInfoMapper;
import io.boot.fast.dao.mapper.SysUserCompanyMapper;
import io.boot.fast.dao.repository.CompanyInfoRepository;
import io.boot.fast.services.feign.client.CompanyInfoGovClient;
import io.boot.fast.services.feign.client.CooperativeEnterpriseApplyClientSup;
import io.boot.fast.services.helper.DictHelper;
import io.boot.fast.services.helper.SecurityUtils;
import io.boot.fast.services.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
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
    private  CompanyInfoRepository companyInfoRepository;

    @Resource
    private  CompanyInfoGovClient companyInfoGovClient;

    @Resource
    private SysUserCompanyMapper userCompanyMapper;

    @Resource
    private ISysUserService sysUserService;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private Environment environment;

    @Autowired
    ICompanyAptitudeService iCompanyAptitudeService;

    @Autowired
    private ICooperativeEnterpriseApplyService applyService;

    @Resource
    private CooperativeEnterpriseApplyClientSup enterpriseApplyClientSup;

    @Override
    public CompanyInfo getCompanyInfo() {
        Long companyId = 2L;
        if (SecurityUtils.getLoginUser()!= null && SecurityUtils.getLoginUser().getCompanyId() != null ){
            companyId = SecurityUtils.getLoginUser().getCompanyId();
        }
        LambdaQueryWrapper<CompanyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyInfo::getId, companyId);
        List<CompanyInfo> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            throw new BusinessException("请先注册企业");
        }
        return list.get(0);
    }


    @Override
    public CompanyInfo getCompanyInfoDefault() {

        LambdaQueryWrapper<CompanyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyInfo::getId, 2);
        wrapper.eq(CompanyInfo::getIsDel, DeleteStatus.ACTIVE.getCode());
        List<CompanyInfo> list = this.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            throw new BusinessException("请先注册企业");
        }
        return list.get(0);
    }

    @Override
    public CompanyInfo getCompanyInfoByUserId(Long userId) {
        return companyInfoMapper.getCompanyInfoByUserId(userId);
    }

    @Override
    public SysUserCompany getUserCompany(SysUserCompany userCompany){
        LambdaQueryWrapper<SysUserCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(userCompany.getCompanyId()!=null, SysUserCompany::getCompanyId, userCompany.getCompanyId());
        wrapper.eq(userCompany.getUserId()!=null, SysUserCompany::getUserId, userCompany.getUserId());
        wrapper.last(" limit 1 ");
        return userCompanyMapper.selectOne(wrapper);
    }

    @Override
    public List<CompanyInfo> queryCompanyList(QueryCompanyInfoDto queryCompanyInfoDto) {
        List<CompanyInfo> list = companyInfoMapper.selectList(getQW(queryCompanyInfoDto));
        for (CompanyInfo companyInfo:list){
           // 查询企业资质统计
           companyInfo.setAptitudeCountVo(iCompanyAptitudeService.aptitudeCountByCompanyId(companyInfo.getId()));
        }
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
        wrapper.eq(CompanyInfo::getIsDel, DeleteStatus.ACTIVE.getCode());
        List<CompanyInfo> companyInfoList = companyInfoMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(companyInfoList)) {
            return null;
        }
        return companyInfoList.get(0);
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

        companyInfo.setCompanyScore(100.0);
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
            companyInfoGovClient.updateCompanyInfoApi(BeanUtil.toBean(companyInfo, CompanyInfoReq.class));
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
                companyInfoGovClient.updateCompanyInfoApi(BeanUtil.toBean(companyInfo, CompanyInfoReq.class));
            } catch (Exception e) {
                return false;
            }
        }

        return true;
    }

    @Override
    public CompanyInfo getCompanyDetailInfo(Long companyId) {
        return this.getById(companyId);
    }

    @Override
    public CompanyInfo selectByAccessKey(String accessKey,String accessSecret) {
        if (StringUtils.isEmpty(accessKey) || StringUtils.isEmpty(accessSecret)) {
            return null;
        }
        LambdaQueryWrapper<CompanyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyInfo::getAccessKey, accessKey);
        wrapper.eq(CompanyInfo::getAccessSecret, accessSecret);
        List<CompanyInfo> companyInfoList = companyInfoMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(companyInfoList)) {
            return null;
        }
        return companyInfoList.get(0);
    }

    @Override
    public Map<Long, CompanyInfo> getCompanyMap() {
        List<CompanyInfo> companyInfoList = this.list();
        if (CollectionUtils.isEmpty(companyInfoList)) {
            return Collections.emptyMap();
        }
        return companyInfoList.stream().collect(Collectors.toMap(CompanyInfo::getId, Function.identity()));
    }

    @Override
    public CompanyOverviewVo overview() {
        int carTypeNum = 0;
        int supportTypeNum = 0;
        int abnormalNum = 0;
        List<Map<String, Object>> list = companyInfoMapper.selectMaps(Wrappers.<CompanyInfo>query()
                .select("company_type,count(*) total_count,count(case when company_stats='0' then 1 end) abnormal_count")
                .lambda()
                .groupBy(CompanyInfo::getCompanyType));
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
        }
        return list;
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
        return i > 0;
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
    public R<Void> deleteByIds(Long[] ids)
    {
        if (ids == null || ids.length == 0) {
            return R.error("删除的id不能为空");
        }
        List<CompanyInfo> companyInfoList = new ArrayList<>();
        for(Long id : ids)
        {
            CompanyInfo tempitem = new CompanyInfo();
            tempitem.setId(id);
            tempitem.setIsDel(DeleteStatus.DELETED.getCode());
            companyInfoList.add(tempitem);
        }
        boolean res = this.updateBatchById(companyInfoList);
        if (res) {
            // 删除合作申请数据
           // applyService.deleteByServiceCompanyId(ids);
            //同步政府端
            companyInfoGovClient.deleteByIds(ids);
            // 删除合作申请数据
           // enterpriseApplyClientSup.deleteByServiceCompanyId(ids);
            return R.success();
        } else {
            return R.error("删除失败");
        }
    }

    private LambdaQueryWrapper<CompanyInfo> getQW(QueryCompanyInfoDto queryCompanyInfoDto) {
        return Wrappers.lambdaQuery(CompanyInfo.class)
                .eq(StringUtils.isNotBlank(queryCompanyInfoDto.getCompanyType()), CompanyInfo::getCompanyType, queryCompanyInfoDto.getCompanyType())
                .eq(StringUtils.isNotBlank(queryCompanyInfoDto.getCompanyName()), CompanyInfo::getCompanyName, queryCompanyInfoDto.getCompanyName())
                .eq(StringUtils.isNotBlank(queryCompanyInfoDto.getCompanyStatus()), CompanyInfo::getCompanyStats, queryCompanyInfoDto.getCompanyStatus())
                .eq(queryCompanyInfoDto.getStatus() != null, CompanyInfo::getStatus, queryCompanyInfoDto.getStatus())
                .eq(queryCompanyInfoDto.getCompanyId() != null, CompanyInfo::getId, queryCompanyInfoDto.getCompanyId())
                .eq(CompanyInfo::getIsDel, 0)
                .eq(StringUtils.isNotBlank(queryCompanyInfoDto.getCompanyCode()), CompanyInfo::getCompanyCode, queryCompanyInfoDto.getCompanyCode())
                .orderByDesc(CompanyInfo::getId);
    }
}
