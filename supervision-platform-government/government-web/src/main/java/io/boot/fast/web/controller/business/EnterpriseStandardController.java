package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.government.EnterpriseStandardGovApi;
import io.boot.fast.api.government.model.req.EnterpriseStandardRelationReq;
import io.boot.fast.api.government.model.req.EnterpriseStandardReq;
import io.boot.fast.api.government.model.res.EnterpriseStandardRelationRes;
import io.boot.fast.api.government.model.res.EnterpriseStandardRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.FlowBusinessTypeEnum;
import io.boot.fast.common.enums.NoticeBusinessTypeEnum;
import io.boot.fast.common.enums.ProcessStatus;
import io.boot.fast.common.enums.TaskErrorAbilityCode;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.dao.domain.dto.workflow.SubmitFlowDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.EnterpriseStandard;
import io.boot.fast.dao.domain.entity.EnterpriseStandardRelation;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.service.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@Api(tags = "企业标准")
@RequestMapping("/business/standard")
public class EnterpriseStandardController extends BaseController implements EnterpriseStandardGovApi {

    @Resource
    private IEnterpriseStandardService enterpriseStandardService;
    @Resource
    private IEnterpriseStandardRelationService enterpriseStandardRelationService;
    @Resource
    private IFlowProcessService iFlowProcessService;
    @Resource
    private ICompanyInfoService iCompanyInfoService;
    @Resource
    private ICompanyCoefficientConfigService coefficientConfigService;
    @Resource
    private IAnnouncementNoticeService announcementNoticeService;

    @ApiOperation("查询标准详情")
    @GetMapping("/detail")
    @PreAuthorize("@ss.hasPermi('business:companyStandard')")
    public R<EnterpriseStandard> detail(Long id) {
        EnterpriseStandard standard = enterpriseStandardService.getById(id);
        List<EnterpriseStandardRelation> list = enterpriseStandardRelationService.list(Wrappers.lambdaQuery(EnterpriseStandardRelation.class).eq(EnterpriseStandardRelation::getStandardCode, standard.getStandardCode()));
        standard.setRelationList(list);
        LoginUser currentUser = getLoginUser();
        if (standard.getProcessId() != null) {
            Set<Long> processIdSet = new HashSet<>(Collections.singletonList(standard.getProcessId()));
            Map<Long, CurrentNodeVo> actionButtonMap = iFlowProcessService.queryActionButtonMap(processIdSet, currentUser);
            if (actionButtonMap.containsKey(standard.getProcessId())) {
                standard.setCurrentNode(actionButtonMap.get(standard.getProcessId()));
            }
        }
        if (standard.getFinalProcessId() != null) {
            Set<Long> processIdSet = new HashSet<>(Collections.singletonList(standard.getFinalProcessId()));
            Map<Long, CurrentNodeVo> actionButtonMap = iFlowProcessService.queryActionButtonMap(processIdSet, currentUser);
            if (actionButtonMap.containsKey(standard.getFinalProcessId())) {
                standard.setCurrentNode(actionButtonMap.get(standard.getFinalProcessId()));
            }
        }
        // 查询流程信息
        if (standard.getProcessId() != null) {
            standard.setFlowProcessVo(iFlowProcessService.queryProcess(standard.getProcessId()));
        }
        // 查询流程信息
        if (standard.getFinalProcessId() != null) {
            standard.setFinalFlowProcessVo(iFlowProcessService.queryProcess(standard.getFinalProcessId()));
        }
        return R.success(standard);
    }

    @ApiOperation("分页查询标准列表")
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermi('business:companyStandard')")
    public R<PageResult<EnterpriseStandard>> page(EnterpriseStandardReq enterpriseStandardReq) {
        startPage();
        LoginUser currentUser = getLoginUser();
        LambdaQueryWrapper<EnterpriseStandard> wrapper = getEnterpriseStandardLambdaQueryWrapper(enterpriseStandardReq);
        List<EnterpriseStandard> list = enterpriseStandardService.list(wrapper);
        Set<Long> processIdSet = list.stream().map(EnterpriseStandard::getProcessId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, CurrentNodeVo> actionButtonMap = iFlowProcessService.queryActionButtonMap(processIdSet, currentUser);
        list.forEach(obj -> {
            if (obj.getProcessId() != null && actionButtonMap.containsKey(obj.getProcessId())) {
                obj.setCurrentNode(actionButtonMap.get(obj.getProcessId()));
            }
        });
        Set<Long> finalProcessIdSet = list.stream().map(EnterpriseStandard::getFinalProcessId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, CurrentNodeVo> finalActionButtonMap = iFlowProcessService.queryActionButtonMap(finalProcessIdSet, currentUser);
        list.forEach(obj -> {
            if (obj.getFinalProcessId() != null && finalActionButtonMap.containsKey(obj.getFinalProcessId())) {
                obj.setCurrentNode(finalActionButtonMap.get(obj.getFinalProcessId()));
            }
        });
        return R.success(PageResult.of(list));
    }

    @ApiOperation("新增企业标准")
    @PostMapping("/add")
    @PreAuthorize("@ss.hasPermi('business:companyStandard')")
    public R<?> add(@Valid @RequestBody EnterpriseStandard enterpriseStandard) {
        // 设置基础信息
        enterpriseStandard.createBaseInfo();

        boolean success = enterpriseStandardService.save(enterpriseStandard);
        if (success) {
            log.info("新增企业标准成功，标准名称：{}", enterpriseStandard.getStandardName());
            return R.success("新增成功");
        } else {
            log.error("新增企业标准失败，标准名称：{}", enterpriseStandard.getStandardName());
            return R.error("新增失败");
        }
    }

    @ApiOperation("修改企业标准")
    @PostMapping("/update")
    @PreAuthorize("@ss.hasPermi('business:companyStandard')")
    public R<?> update(@Valid @RequestBody EnterpriseStandard enterpriseStandard) {
        if (enterpriseStandard.getId() == null) {
            return R.error("ID不能为空");
        }

        // 设置更新信息
        enterpriseStandard.updateBaseInfo();

        boolean success = enterpriseStandardService.updateById(enterpriseStandard);
        if (success) {
            log.info("修改企业标准成功，ID：{}", enterpriseStandard.getId());
            return R.success("修改成功");
        } else {
            log.error("修改企业标准失败，ID：{}", enterpriseStandard.getId());
            return R.error("修改失败");
        }
    }

    @PostMapping("/push")
    @ApiOperation("企业端推送数据")
    @Override
    public R<Boolean> pushData(@RequestBody EnterpriseStandardReq enterpriseStandardReq) {
        if (Objects.isNull(enterpriseStandardReq.getStandardCode())) {
            return R.error("无code码,推送失败");
        }
        EnterpriseStandard enterpriseStandard = enterpriseStandardService.getOne(Wrappers.lambdaQuery(EnterpriseStandard.class)
                .eq(EnterpriseStandard::getStandardCode, enterpriseStandardReq.getStandardCode()).last("limit 1"));

        if (Objects.isNull(enterpriseStandard)) {
            enterpriseStandard = new EnterpriseStandard();
            //新增
            BeanUtils.copyProperties(enterpriseStandardReq, enterpriseStandard);
            boolean save = enterpriseStandardService.save(enterpriseStandard);
            //默认关联
            addRelation(enterpriseStandard);
            if (save) {
                // 发送消息通知
                String title = "标准制定待审批通知";
                String content = "收到" + enterpriseStandardReq.getCompanyName() + "发起的标准制定待初审，标准编号【" + enterpriseStandardReq.getStandardCode() + "】，请及时处理!";
                announcementNoticeService.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.QY_STANDARD.getBusinessType());
                return R.success(true);
            } else {
                return R.error();
            }
        } else {
            //更新
            BeanUtils.copyProperties(enterpriseStandardReq, enterpriseStandard);
            addRelation(enterpriseStandard);
            boolean update = enterpriseStandardService.updateById(enterpriseStandard);
            if (update && enterpriseStandard.getAuditStatus() == ProcessStatus.SQZ.getCode()
                    && enterpriseStandard.getAuditStage() == 2) {
                // 发送消息通知
                String title = "标准制定待审批通知";
                String content = "收到" + enterpriseStandardReq.getCompanyName() + "发起的标准制定待终审，标准编号【" + enterpriseStandardReq.getStandardCode() + "】，请及时处理!";
                announcementNoticeService.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.QY_STANDARD.getBusinessType());
            }
            if (update && enterpriseStandard.getAuditStatus() == ProcessStatus.SQTG.getCode()
                    && enterpriseStandard.getAuditStage() == 2) {
                // 添加加分记录
                coefficientConfigService.calculateAddScore(enterpriseStandard.getCompanyId(),
                        TaskErrorAbilityCode.STANDARD_RELATION.getCode(), enterpriseStandard.getStandardCode());
                return R.success(true);
            } else {
                return R.error();
            }
        }
    }

    @Override
    @PostMapping("/pagelist")
    public R<PageResult<EnterpriseStandardRes>> pagelist(@RequestBody EnterpriseStandardReq enterpriseStandardReq) {
        startPage();
        enterpriseStandardReq.setAuditStatus(ProcessStatus.SQTG.getCode());
        List<EnterpriseStandard> list = enterpriseStandardService.listWithRelation(enterpriseStandardReq);
        List<EnterpriseStandardRelation> enterpriseStandardRelationList = enterpriseStandardRelationService.list();
        Map<String, List<EnterpriseStandardRelation>> relationMap = enterpriseStandardRelationList.stream().collect(Collectors.groupingBy(EnterpriseStandardRelation::getStandardCode));
        return R.success(PageResult.of(list, x -> {
            EnterpriseStandardRes res = new EnterpriseStandardRes();
            BeanUtils.copyProperties(x, res);
            if (enterpriseStandardReq.getCompanyCode() != null && enterpriseStandardReq.getCompanyCode().equals(res.getCompanyCode())) {
                res.setIsRelated(1);
                return res;
            }
            if (relationMap.containsKey(res.getStandardCode())) {
                List<EnterpriseStandardRelation> enterpriseStandardRelations = relationMap.get(res.getStandardCode());
                enterpriseStandardRelations.forEach(relation -> {
                    if (enterpriseStandardReq.getCompanyCode() != null && enterpriseStandardReq.getCompanyCode().equals(relation.getCompanyCode())) {
                        res.setIsRelated(relation.getIsRelated());
                        res.setImplementDate(relation.getPlannedImplementDate());
                    }
                });
            }
            return res;
        }));
    }

    @Override
    @GetMapping("/detailByCode")
    public R<EnterpriseStandardRes> detailByCode(@RequestParam("standardCode") String standardCode, @RequestParam("companyId") Long companyId) {
        EnterpriseStandard enterpriseStandard = enterpriseStandardService.getOne(Wrappers.lambdaQuery(EnterpriseStandard.class)
                .eq(EnterpriseStandard::getStandardCode, standardCode).last("limit 1"));

        EnterpriseStandardRes enterpriseStandardRes = new EnterpriseStandardRes();
        BeanUtils.copyProperties(enterpriseStandard, enterpriseStandardRes);
        EnterpriseStandardRelation enterpriseStandardRelation = enterpriseStandardRelationService.getOne(Wrappers.lambdaQuery(EnterpriseStandardRelation.class)
                .eq(EnterpriseStandardRelation::getCompanyId, companyId)
                .eq(EnterpriseStandardRelation::getStandardCode, enterpriseStandard.getStandardCode()).last("limit 1"));
        if (Objects.nonNull(enterpriseStandardRelation)) {
            enterpriseStandardRes.setIsRelated(enterpriseStandardRelation.getIsRelated());
            enterpriseStandardRes.setRelationRemark(enterpriseStandardRelation.getRelationRemark());
            enterpriseStandardRes.setPlannedImplementDate(enterpriseStandardRelation.getPlannedImplementDate());
        }
        enterpriseStandardRes.setRelationResList(relationList(standardCode));
        return R.success(enterpriseStandardRes);
    }

    public List<EnterpriseStandardRelationRes> relationList(String standardCode) {

        List<EnterpriseStandardRelation> enterpriseStandardRelation = enterpriseStandardRelationService.list(Wrappers.lambdaQuery(EnterpriseStandardRelation.class)
                .eq(EnterpriseStandardRelation::getStandardCode, standardCode));
        if (CollectionUtils.isEmpty(enterpriseStandardRelation)) {
            return new ArrayList<>();
        }
        return enterpriseStandardRelation.stream().map(obj -> {
            EnterpriseStandardRelationRes res = new EnterpriseStandardRelationRes();
            BeanUtils.copyProperties(obj, res);
            return res;
        }).collect(Collectors.toList());
    }

    @PostMapping("/related")
    public R<Void> related(@RequestBody EnterpriseStandardRelationReq enterpriseStandardRelationReq) {
        EnterpriseStandardRelation existOne = enterpriseStandardRelationService.getOne(Wrappers.lambdaQuery(EnterpriseStandardRelation.class)
                .eq(EnterpriseStandardRelation::getCompanyId, enterpriseStandardRelationReq.getCompanyId())
                .eq(EnterpriseStandardRelation::getStandardCode, enterpriseStandardRelationReq.getStandardCode())
                .last("limit 1"));

        if (enterpriseStandardRelationReq.getIsRelated() == 0) {
            enterpriseStandardRelationReq.setPlannedImplementDate(null);
        }
        if (Objects.isNull(existOne)) {
            EnterpriseStandardRelation relation = new EnterpriseStandardRelation();
            BeanUtils.copyProperties(enterpriseStandardRelationReq, relation);
            relation.setCreateTime(LocalDateTime.now());
            enterpriseStandardRelationService.save(relation);
        } else {
            enterpriseStandardRelationService.update(
                    Wrappers.lambdaUpdate(EnterpriseStandardRelation.class)
                            .set(EnterpriseStandardRelation::getIsRelated, enterpriseStandardRelationReq.getIsRelated())
                            .set(EnterpriseStandardRelation::getPlannedImplementDate, enterpriseStandardRelationReq.getPlannedImplementDate())
                            .set(EnterpriseStandardRelation::getRelationRemark, enterpriseStandardRelationReq.getRelationRemark())
                            .set(EnterpriseStandardRelation::getUpdateTime, LocalDateTime.now())
                            .eq(EnterpriseStandardRelation::getCompanyId, enterpriseStandardRelationReq.getCompanyId())
                            .eq(EnterpriseStandardRelation::getStandardCode, enterpriseStandardRelationReq.getStandardCode())
            );
        }

        List<EnterpriseStandardRelation> list = enterpriseStandardRelationService.list(Wrappers.lambdaQuery(EnterpriseStandardRelation.class)
                .eq(EnterpriseStandardRelation::getStandardCode, enterpriseStandardRelationReq.getStandardCode()));
        Set<Long> companyIdSet = list.stream().map(EnterpriseStandardRelation::getCompanyId).collect(Collectors.toSet());
        List<CompanyInfo> companyInfos = iCompanyInfoService.list(Wrappers.lambdaQuery(CompanyInfo.class).eq(CompanyInfo::getIsDel, 0));
        //如果关系表中的企业数量大于等于现有企业数量，则触发终审
        if (companyIdSet.size() >= companyInfos.size()) {
            EnterpriseStandard enterpriseStandard = enterpriseStandardService.getOne(Wrappers.lambdaQuery(EnterpriseStandard.class)
                    .eq(EnterpriseStandard::getStandardCode, enterpriseStandardRelationReq.getStandardCode()).last("limit 1"));
            if (enterpriseStandard == null) {
                return R.error("没有查询到数据");
            }
            SubmitFlowDto submitFlowDto = new SubmitFlowDto();
            submitFlowDto.setBusinessType(FlowBusinessTypeEnum.QYBZ_FINAL.getBusinessType());
            submitFlowDto.setBusinessId(enterpriseStandard.getStandardCode());
            submitFlowDto.setSubmitUserId(getUserId());
            if (org.apache.commons.lang3.StringUtils.isBlank(submitFlowDto.getWorkflowCode())) {
                submitFlowDto.setWorkflowCode(SubmitFlowDto.COMMON_WORKFLOW);
            }
            submitFlowDto.setCompanyId(enterpriseStandard.getCompanyId());
            iFlowProcessService.submitFlow(submitFlowDto, getLoginUser());
        }
        return R.success();
    }

    @Override
    @GetMapping("/updateByCode")
    public R<Void> updateByCode(String standardCode, Long companyId) {
        EnterpriseStandard enterpriseStandard = enterpriseStandardService.getOne(Wrappers.lambdaQuery(EnterpriseStandard.class)
                .eq(EnterpriseStandard::getStandardCode, standardCode)
                .eq(EnterpriseStandard::getCompanyId, companyId).last("limit 1"));
        enterpriseStandard.setIsDel(1);
        enterpriseStandardService.updateById(enterpriseStandard);
        return R.success();
    }

    private static LambdaQueryWrapper<EnterpriseStandard> getEnterpriseStandardLambdaQueryWrapper(EnterpriseStandardReq enterpriseStandardReq) {
        // 构建查询条件
        LambdaQueryWrapper<EnterpriseStandard> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(EnterpriseStandard::getIsDel, 0);
        // 基础查询条件
        if (Objects.isNull(enterpriseStandardReq)) {
            return wrapper;
        }

        // standardCode 模糊查询
        if (StringUtils.isNotBlank(enterpriseStandardReq.getStandardCode())) {
            wrapper.like(EnterpriseStandard::getStandardCode, enterpriseStandardReq.getStandardCode());
        }

        if (StringUtils.isNotBlank(enterpriseStandardReq.getStandardName())) {
            wrapper.like(EnterpriseStandard::getStandardName, enterpriseStandardReq.getStandardName());
        }
        if (StringUtils.isNotBlank(enterpriseStandardReq.getPublishUnit())) {
            wrapper.like(EnterpriseStandard::getPublishUnit, enterpriseStandardReq.getPublishUnit());
        }

        // standardCategory 精确查询
        if (Objects.nonNull(enterpriseStandardReq.getStandardCategory())) {
            wrapper.eq(EnterpriseStandard::getStandardCategory, enterpriseStandardReq.getStandardCategory());
        }

        // auditStatus 精确查询
        if (Objects.nonNull(enterpriseStandardReq.getAuditStatus())) {
            wrapper.eq(EnterpriseStandard::getAuditStatus, enterpriseStandardReq.getAuditStatus());
        }

        // auditStage 精确查询
        if (Objects.nonNull(enterpriseStandardReq.getAuditStage())) {
            wrapper.eq(EnterpriseStandard::getAuditStage, enterpriseStandardReq.getAuditStage());
        }

        // reportTime 范围查询 [start, end] 闭区间
        if (Objects.nonNull(enterpriseStandardReq.getReportTimeStart()) && Objects.nonNull(enterpriseStandardReq.getReportTimeEnd())) {
            wrapper.between(EnterpriseStandard::getReportTime, enterpriseStandardReq.getReportTimeStart(), enterpriseStandardReq.getReportTimeEnd());
        } else if (Objects.nonNull(enterpriseStandardReq.getReportTimeStart())) {
            wrapper.ge(EnterpriseStandard::getReportTime, enterpriseStandardReq.getReportTimeStart());
        } else if (Objects.nonNull(enterpriseStandardReq.getReportTimeEnd())) {
            wrapper.le(EnterpriseStandard::getReportTime, enterpriseStandardReq.getReportTimeEnd());
        }

        // auditTime 范围查询 [start, end] 闭区间
        if (Objects.nonNull(enterpriseStandardReq.getAuditTimeStart()) && Objects.nonNull(enterpriseStandardReq.getAuditTimeEnd())) {
            wrapper.between(EnterpriseStandard::getAuditTime, enterpriseStandardReq.getAuditTimeStart(), enterpriseStandardReq.getAuditTimeEnd());
        } else if (enterpriseStandardReq.getAuditTimeStart() != null) {
            wrapper.ge(EnterpriseStandard::getAuditTime, enterpriseStandardReq.getAuditTimeStart());
        } else if (enterpriseStandardReq.getAuditTimeEnd() != null) {
            wrapper.le(EnterpriseStandard::getAuditTime, enterpriseStandardReq.getAuditTimeEnd());
        }

        // 按创建时间倒序排列
        wrapper.orderByDesc(EnterpriseStandard::getCreateTime);
        return wrapper;
    }

    private void addRelation(EnterpriseStandard enterpriseStandard) {
        EnterpriseStandardRelation standardRelation = enterpriseStandardRelationService.getOne(Wrappers.lambdaQuery(EnterpriseStandardRelation.class)
                .eq(EnterpriseStandardRelation::getStandardCode, enterpriseStandard.getStandardCode())
                .eq(EnterpriseStandardRelation::getCompanyId, enterpriseStandard.getCompanyId()).last("limit 1"));
        EnterpriseStandardRelation enterpriseStandardRelation = new EnterpriseStandardRelation();
        enterpriseStandardRelation.setStandardId(enterpriseStandard.getId());
        enterpriseStandardRelation.setStandardCode(enterpriseStandard.getStandardCode());
        enterpriseStandardRelation.setStandardName(enterpriseStandard.getStandardName());
        enterpriseStandardRelation.setIsRelated(1);
        enterpriseStandardRelation.setCompanyId(enterpriseStandard.getCompanyId());
        enterpriseStandardRelation.setCompanyName(enterpriseStandard.getCompanyName());
        enterpriseStandardRelation.setCompanyCode(enterpriseStandard.getCompanyCode());
        if (Objects.isNull(standardRelation)) {
            enterpriseStandardRelation.setPlannedImplementDate(enterpriseStandard.getImplementDate());
            enterpriseStandardRelation.setCreateTime(LocalDateTime.now());
            enterpriseStandardRelationService.save(enterpriseStandardRelation);
        } else {
            BeanUtils.copyProperties(standardRelation, enterpriseStandardRelation);
            enterpriseStandardRelation.setUpdateTime(LocalDateTime.now());
            enterpriseStandardRelationService.updateById(standardRelation);
        }
        if (enterpriseStandard.getAuditStage() == 2 && enterpriseStandard.getAuditStatus() == 302) {
            enterpriseStandardRelationService.remove(Wrappers.lambdaQuery(EnterpriseStandardRelation.class)
                    .eq(EnterpriseStandardRelation::getStandardCode, enterpriseStandard.getStandardCode()));
        }

    }
}