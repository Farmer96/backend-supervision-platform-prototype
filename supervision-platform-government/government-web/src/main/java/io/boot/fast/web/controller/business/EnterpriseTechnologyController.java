package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.company.model.req.EnterpriseTechnologyReq;
import io.boot.fast.api.government.EnterpriseTechnologyGovApi;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.*;
import io.boot.fast.dao.domain.entity.EnterpriseTechnology;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.service.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@Api(tags = "企业技术")
@RequestMapping("/business/technology")
public class EnterpriseTechnologyController extends BaseController implements EnterpriseTechnologyGovApi {

    @Resource
    private IEnterpriseTechnologyService enterpriseTechnologyService;
    @Autowired
    private IFlowProcessService iFlowProcessService;
    @Autowired
    private ICompanyCoefficientConfigService coefficientConfigService;
    @Autowired
    private ICompanyInfoService companyInfoService;

    @Resource
    private IAnnouncementNoticeService announcementNoticeService;

    @ApiOperation("查询技术详情")
    @GetMapping("/detail")
    //@PreAuthorize("@ss.hasPermi('business:companyTechnology')")
    public R<EnterpriseTechnology> detail(Long id) {
        EnterpriseTechnology technology = enterpriseTechnologyService.getById(id);
        LoginUser currentUser = getLoginUser();
        if (technology.getProcessId() != null) {
            Set<Long> processIdSet = new HashSet<>(Collections.singletonList(technology.getProcessId()));
            Map<Long, CurrentNodeVo> actionButtonMap = iFlowProcessService.queryActionButtonMap(processIdSet, currentUser);
            if (actionButtonMap.containsKey(technology.getProcessId())) {
                technology.setCurrentNode(actionButtonMap.get(technology.getProcessId()));
            }
        }
        // 查询流程信息
        if (technology.getProcessId() != null) {
            technology.setFlowProcessVo(iFlowProcessService.queryProcess(technology.getProcessId()));
        }

        return R.success(technology);
    }

    @ApiOperation("分页查询技术列表")
    @GetMapping("/page")
    //@PreAuthorize("@ss.hasPermi('business:companyTechnology')")
    public R<PageResult<EnterpriseTechnology>> page(EnterpriseTechnology enterpriseTechnology) {
        startPage();
        LoginUser currentUser = getLoginUser();
        List<EnterpriseTechnology> list = enterpriseTechnologyService.list(Wrappers.lambdaQuery(EnterpriseTechnology.class)
                .like(StringUtils.isNotBlank(enterpriseTechnology.getTechName()), EnterpriseTechnology::getTechName, enterpriseTechnology.getTechName())
                .like(StringUtils.isNotBlank(enterpriseTechnology.getTechTypeName()), EnterpriseTechnology::getTechTypeName, enterpriseTechnology.getTechTypeName())
                .eq(Objects.nonNull(enterpriseTechnology.getAuditStatus()), EnterpriseTechnology::getAuditStatus, enterpriseTechnology.getAuditStatus())
                .ge(Objects.nonNull(enterpriseTechnology.getQueryStartTime()), EnterpriseTechnology::getCreateTime, enterpriseTechnology.getQueryStartTime())
                .ge(Objects.nonNull(enterpriseTechnology.getApprovalTimeStart()), EnterpriseTechnology::getAuditTime, enterpriseTechnology.getApprovalTimeStart())
                .le(Objects.nonNull(enterpriseTechnology.getQueryEndTime()), EnterpriseTechnology::getCreateTime, enterpriseTechnology.getQueryEndTime())
                .le(Objects.nonNull(enterpriseTechnology.getApprovalTimeEnd()), EnterpriseTechnology::getAuditTime, enterpriseTechnology.getApprovalTimeEnd())
                .eq(EnterpriseTechnology::getIsDel, DeleteStatus.ACTIVE.getIntCode())
                .orderByAsc(EnterpriseTechnology::getAuditStatus)
                .orderByDesc(EnterpriseTechnology::getCreateTime));
        Set<Long> processIdSet = list.stream().map(EnterpriseTechnology::getProcessId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, CurrentNodeVo> actionButtonMap = iFlowProcessService.queryActionButtonMap(processIdSet, currentUser);
        list.forEach(obj -> {
            if (obj.getProcessId() != null && actionButtonMap.containsKey(obj.getProcessId())) {
                obj.setCurrentNode(actionButtonMap.get(obj.getProcessId()));
            }
        });
        return R.success(PageResult.of(list));
    }

    @PostMapping("/push")
    @ApiOperation("企业端推送数据")
    @Override
    public R<Boolean> pushData(@RequestBody EnterpriseTechnologyReq enterpriseTechnologyReq) {
        if (Objects.isNull(enterpriseTechnologyReq.getTechnologyCode())) {
            return R.error("无code码,推送失败");
        }
        EnterpriseTechnology enterpriseTechnology = enterpriseTechnologyService.getOne(Wrappers.lambdaQuery(EnterpriseTechnology.class)
                .eq(EnterpriseTechnology::getTechnologyCode, enterpriseTechnologyReq.getTechnologyCode()));

        if (Objects.isNull(enterpriseTechnology)) {
            enterpriseTechnology = new EnterpriseTechnology();
            //新增
            BeanUtils.copyProperties(enterpriseTechnologyReq, enterpriseTechnology);
            boolean save = enterpriseTechnologyService.save(enterpriseTechnology);
            if (save) {
                // 发送消息通知
                String title = "企业技术待审批通知";
                String content = "收到" + enterpriseTechnologyReq.getCompanyName() + "发起的企业技术待审批，证书编号【" + enterpriseTechnologyReq.getTechnologyCode() + "】，请及时处理!";
                announcementNoticeService.sendNoticeMessage(title, content, NoticeBusinessTypeEnum.QY_TECH.getBusinessType());
                return R.success(true);
            } else {
                return R.error();
            }
        } else {
            //更新
            BeanUtils.copyProperties(enterpriseTechnologyReq, enterpriseTechnology);
            boolean update = enterpriseTechnologyService.updateById(enterpriseTechnology);
            if (update && enterpriseTechnology.getAuditStatus() == ProcessStatus.SQTG.getCode()) {
                // 添加加分记录
                if (enterpriseTechnology.getTechType().equals(CompanyTechType.GMSF.getDictCode())) {
                    coefficientConfigService.calculateAddScore(enterpriseTechnology.getCompanyId(),
                            TaskErrorAbilityCode.COMPANY_TECH.getCode(), enterpriseTechnology.getTechnologyCode());
                }
                return R.success(true);
            } else {
                return R.error();
            }
        }
    }

    @Override
    @GetMapping("/delete")
    @ApiOperation("删除数据")
    public void deleteById(@RequestParam("technologyCode") String technologyCode, @RequestParam("companyId") Long companyId) {
        EnterpriseTechnology enterpriseTechnology = enterpriseTechnologyService.getOne(Wrappers.lambdaQuery(EnterpriseTechnology.class)
                .eq(EnterpriseTechnology::getCompanyId, companyId).eq(EnterpriseTechnology::getTechnologyCode, technologyCode));
        if (enterpriseTechnology != null) {
            enterpriseTechnology.setIsDel(DeleteStatus.DELETED.getIntCode());
            enterpriseTechnology.updateBaseInfo();
            enterpriseTechnologyService.updateById(enterpriseTechnology);
        }
    }
}