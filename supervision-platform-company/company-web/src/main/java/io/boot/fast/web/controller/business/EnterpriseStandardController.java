package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.company.EnterpriseStandardApi;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.government.model.req.EnterpriseStandardRelationReq;
import io.boot.fast.api.government.model.req.EnterpriseStandardReq;
import io.boot.fast.api.government.model.res.EnterpriseStandardRelationRes;
import io.boot.fast.api.government.model.res.EnterpriseStandardRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.EnterpriseStandard;
import io.boot.fast.dao.mapper.TaskInfoMapper;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.client.EnterpriseStandardGovClient;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.IEnterpriseStandardService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@RestController
@Api(tags = "企业标准")
@RequestMapping("/business/standard")
public class EnterpriseStandardController extends BaseController implements EnterpriseStandardApi {

    @Resource
    private IEnterpriseStandardService enterpriseStandardService;
    @Resource
    private ICompanyInfoService iCompanyInfoService;
    @Autowired
    private TaskInfoMapper taskInfoMapper;
    @Autowired
    private EnterpriseStandardGovClient enterpriseStandardGovClient;

    @ApiOperation("查询标准详情")
    @GetMapping("/detail")
    @PreAuthorize("@ss.hasPermi('business:companyStandard')")
    public R<EnterpriseStandard> detail(Long id) {
        EnterpriseStandard standard = enterpriseStandardService.getById(id);
        return R.success(standard);
    }

    @ApiOperation("分页查询标准列表-未审核通过的")
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermi('business:companyStandard')")
    public R<PageResult<EnterpriseStandardRes>> page(EnterpriseStandard enterpriseStandard) {
        startPage();

        // 创建查询条件包装器
        LambdaQueryWrapper<EnterpriseStandard> wrapper = Wrappers.lambdaQuery();

        // 添加模糊查询条件
        if (StringUtils.isNotBlank(enterpriseStandard.getStandardCode())) {
            wrapper.like(EnterpriseStandard::getStandardCode, enterpriseStandard.getStandardCode());
        }
        if (StringUtils.isNotBlank(enterpriseStandard.getStandardName())) {
            wrapper.like(EnterpriseStandard::getStandardName, enterpriseStandard.getStandardName());
        }
        if (StringUtils.isNotBlank(enterpriseStandard.getPublishUnit())) {
            wrapper.like(EnterpriseStandard::getPublishUnit, enterpriseStandard.getPublishUnit());
        }

        // 添加其他精确查询条件（如果有）
        if (enterpriseStandard.getStandardCategory() != null) {
            wrapper.eq(EnterpriseStandard::getStandardCategory, enterpriseStandard.getStandardCategory());
        }
        if (enterpriseStandard.getAuditStatus() != null) {
            wrapper.eq(EnterpriseStandard::getAuditStatus, enterpriseStandard.getAuditStatus());
        }

        // 添加排序条件
        wrapper.eq(EnterpriseStandard::getIsDel, 0)
                .orderByAsc(EnterpriseStandard::getAuditStatus)
                .orderByDesc(EnterpriseStandard::getReportTime)
                .orderByDesc(EnterpriseStandard::getAuditTime);

        //todo 政府端关联数据同步企业端
        List<EnterpriseStandard> list = enterpriseStandardService.list(wrapper);


        return R.success(PageResult.of(list, x -> {
            R<EnterpriseStandardRes> enterpriseStandardResR = enterpriseStandardGovClient.detailByCode(x.getStandardCode(), getLoginUser().getCompanyId());
            EnterpriseStandardRes data = enterpriseStandardResR.getData();
            if (Objects.nonNull(data) && x.getAuditStage() == 2) {
                List<EnterpriseStandardRelationRes> relationResList = data.getRelationResList();
                if (CollectionUtils.isNotEmpty(relationResList)) {
                    Optional<EnterpriseStandardRelationRes> maxDateRecord = relationResList.stream()
                            .max(Comparator.comparing(EnterpriseStandardRelationRes::getPlannedImplementDate));
                    maxDateRecord.ifPresent(enterpriseStandardRelationRes -> data.setImplementDate(enterpriseStandardRelationRes.getPlannedImplementDate()));
                }
                return data;
            } else {
                EnterpriseStandardRes res = new EnterpriseStandardRes();
                BeanUtils.copyProperties(x, res);
                return res;
            }
        }));
    }

    @ApiOperation("分页查询标准列表-审核通过的")
    @PostMapping("/pageList")
    @PreAuthorize("@ss.hasPermi('business:companyStandard')")
    public R<PageResult<EnterpriseStandardRes>> pageList(@RequestBody EnterpriseStandardReq enterpriseStandardReq) {
        CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();
        enterpriseStandardReq.setCompanyId(companyInfo.getId());
        enterpriseStandardReq.setCompanyCode(companyInfo.getCompanyCode());
        return enterpriseStandardGovClient.pagelist(enterpriseStandardReq);
    }

    @ApiOperation("查询标准详情")
    @GetMapping("/detailByCode")
    @PreAuthorize("@ss.hasPermi('business:companyStandard')")
    public R<EnterpriseStandardRes> detailByCode(String standardCode) {
        return enterpriseStandardGovClient.detailByCode(standardCode, getLoginUser().getCompanyId());
    }

    @ApiOperation("企业关联标准")
    @PostMapping("/related")
    public R<Void> related(@RequestBody EnterpriseStandardRelationReq enterpriseStandardRelationReq) {
        LoginUser loginUser = getLoginUser();
        enterpriseStandardRelationReq.setCompanyId(loginUser.getCompanyId());
        enterpriseStandardRelationReq.setCompanyName(loginUser.getCompanyName());
        enterpriseStandardRelationReq.setCompanyCode(loginUser.getCompanyCode());
        return enterpriseStandardGovClient.related(enterpriseStandardRelationReq);
    }

    @ApiOperation("新增企业标准")
    @PostMapping("/add")
    @PreAuthorize("@ss.hasPermi('business:companyStandard')")
    public R<?> add(@Valid @RequestBody EnterpriseStandard enterpriseStandard) {
        CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();
        enterpriseStandard.setCompanyId(companyInfo.getId());
        enterpriseStandard.setCompanyName(companyInfo.getCompanyName());
        enterpriseStandard.setCompanyCode(companyInfo.getCompanyCode());
        enterpriseStandard.setPublishUnit(companyInfo.getCompanyName());
        // 设置基础信息
        enterpriseStandard.createBaseInfo();
        LoginUser loginUser = getLoginUser();
        enterpriseStandard.setCreator(loginUser.getUsername());
        enterpriseStandard.setCreatorId(loginUser.getUserId());
        enterpriseStandard.setStandardCode(taskInfoMapper.generateTaskCode("QYBZ"));
        boolean success = enterpriseStandardService.save(enterpriseStandard);
        if (success) {
            log.info("新增企业标准成功，标准名称：{}", enterpriseStandard.getStandardName());
            return R.success(enterpriseStandard.getId());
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
        LoginUser loginUser = getLoginUser();
        enterpriseStandard.updateBaseInfo();
        enterpriseStandard.setUpdater(loginUser.getUsername());
        enterpriseStandard.setUpdaterId(loginUser.getUserId());
        boolean success = enterpriseStandardService.updateById(enterpriseStandard);
        if (success) {
            log.info("修改企业标准成功，ID：{}", enterpriseStandard.getId());
            return R.success(enterpriseStandard.getId());
        } else {
            log.error("修改企业标准失败，ID：{}", enterpriseStandard.getId());
            return R.error("修改失败");
        }
    }

    @ApiOperation("删除企业标准")
    @PreAuthorize("@ss.hasPermi('business:companyStandard')")
    @GetMapping("/delete")
    public R<?> delete(Long id) {
        if (id == null) {
            return R.error("ID不能为空");
        }
        EnterpriseStandard standard = enterpriseStandardService.getById(id);
        LoginUser loginUser = getLoginUser();
        standard.updateBaseInfo();
        standard.setUpdater(loginUser.getUsername());
        standard.setUpdaterId(loginUser.getUserId());
        standard.setIsDel(1);
        boolean success = enterpriseStandardService.updateById(standard);
        if (success) {
            log.info("删除企业标准成功，ID：{}", id);
            enterpriseStandardGovClient.updateByCode(standard.getStandardCode(), getLoginUser().getCompanyId());
            return R.success("删除成功");
        } else {
            log.error("删除企业标准失败，ID：{}", id);
            return R.error("删除失败");
        }
    }

    @ApiOperation("上报企业标准")
    @GetMapping("/report")
    @PreAuthorize("@ss.hasPermi('business:companyStandard')")
    public R<?> report(Long id) {
        if (id == null) {
            return R.error("ID不能为空");
        }
        EnterpriseStandard standard = new EnterpriseStandard();
        standard.setId(id);
        standard.setReportTime(LocalDateTime.now());
        standard.updateBaseInfo();
        LoginUser loginUser = getLoginUser();
        standard.setUpdater(loginUser.getUsername());
        standard.setUpdaterId(loginUser.getUserId());
        boolean success = enterpriseStandardService.updateById(standard);
        //todo:创建流程,推送政府端
        if (success) {
            log.info("上报企业标准成功，ID：{}", id);
            enterpriseStandardService.submitFlow(id, getLoginUser());
            return R.success("上报成功");
        } else {
            log.error("上报企业标准失败，ID：{}", id);
            return R.error("上报失败");
        }
    }

    /**
     * 数据提交政府端审批
     *
     * @param id
     * @return
     */
    @GetMapping("/submitFlowId")
    @ApiOperation("数据提交政府端审批id")
    @PreAuthorize("@ss.hasPermi('business:companyStandard')")
    public R<Void> submitFlowId(@RequestParam("id") Long id) {
        return enterpriseStandardService.submitFlow(id, getLoginUser());
    }


    @PostMapping("/approveNotify")
    @Log(title = "任务流程审批回调", businessType = OperateType.OTHER)
    @ApiOperation("任务流程审批回调")
    public R<Void> approveNotify(@RequestBody @Valid ApproveNotifyReq approveNotifyReq) {
        return enterpriseStandardService.approveNotify(approveNotifyReq);
    }

    @PostMapping("/approveFinalNotify")
    @Log(title = "任务流程审批回调", businessType = OperateType.OTHER)
    @ApiOperation("任务流程审批回调")
    public R<Void> approveFinalNotify(@RequestBody @Valid ApproveNotifyReq approveNotifyReq) {
        return enterpriseStandardService.approveFinalNotify(approveNotifyReq);
    }
}