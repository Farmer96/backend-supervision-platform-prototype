package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.company.EnterpriseTechnologyApi;
import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.EnterpriseTechnology;
import io.boot.fast.dao.mapper.TaskInfoMapper;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.client.EnterpriseTechnologyGovClient;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.IEnterpriseTechnologyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Slf4j
@RestController
@Api(tags = "企业技术")
@RequestMapping("/business/technology")
public class EnterpriseTechnologyController extends BaseController implements EnterpriseTechnologyApi {

    @Resource
    private IEnterpriseTechnologyService enterpriseTechnologyService;
    @Resource
    private ICompanyInfoService iCompanyInfoService;
    @Resource
    private TaskInfoMapper taskInfoMapper;
    @Resource
    private EnterpriseTechnologyGovClient enterpriseTechnologyGovClient;

    @ApiOperation("查询技术详情")
    @GetMapping("/detail")
    @PreAuthorize("@ss.hasPermi('business:companyTechnology')")
    public R<EnterpriseTechnology> detail(Long id) {
        EnterpriseTechnology technology = enterpriseTechnologyService.getById(id);
        return R.success(technology);
    }

    @ApiOperation("分页查询技术列表")
    @GetMapping("/page")
    @PreAuthorize("@ss.hasPermi('business:companyTechnology')")
    public R<PageResult<EnterpriseTechnology>> page(EnterpriseTechnology enterpriseTechnology) {
        startPage();
        List<EnterpriseTechnology> list = enterpriseTechnologyService.list(Wrappers.lambdaQuery(EnterpriseTechnology.class)
                .like(StringUtils.isNotBlank(enterpriseTechnology.getTechName()), EnterpriseTechnology::getTechName, enterpriseTechnology.getTechName())
                .like(StringUtils.isNotBlank(enterpriseTechnology.getTechTypeName()), EnterpriseTechnology::getTechTypeName, enterpriseTechnology.getTechTypeName())
                .eq(Objects.nonNull(enterpriseTechnology.getAuditStatus()), EnterpriseTechnology::getAuditStatus, enterpriseTechnology.getAuditStatus())
                .eq(Objects.nonNull(enterpriseTechnology.getReportStatus()), EnterpriseTechnology::getReportStatus, enterpriseTechnology.getReportStatus())
                .ge(Objects.nonNull(enterpriseTechnology.getStartTime()), EnterpriseTechnology::getCreateTime, enterpriseTechnology.getStartTime())
                .ge(Objects.nonNull(enterpriseTechnology.getAuditStartTime()), EnterpriseTechnology::getAuditTime, enterpriseTechnology.getAuditStartTime())
                .le(Objects.nonNull(enterpriseTechnology.getEndTime()), EnterpriseTechnology::getCreateTime, enterpriseTechnology.getEndTime())
                .le(Objects.nonNull(enterpriseTechnology.getAuditEndTime()), EnterpriseTechnology::getAuditTime, enterpriseTechnology.getAuditEndTime())
                .eq(EnterpriseTechnology::getIsDel, 0)
                .orderByAsc(EnterpriseTechnology::getAuditStatus)
                .orderByDesc(EnterpriseTechnology::getCreateTime));
        return R.success(PageResult.of(list));
    }

    @ApiOperation("新增企业技术")
    @PostMapping("/add")
    @PreAuthorize("@ss.hasPermi('business:companyTechnology')")
    public R<Long> add(@Valid @RequestBody EnterpriseTechnology enterpriseTechnology) {
        CompanyInfo companyInfo = iCompanyInfoService.getCompanyInfo();
        enterpriseTechnology.setCompanyId(companyInfo.getId());
        enterpriseTechnology.setCompanyName(companyInfo.getCompanyName());
        enterpriseTechnology.setCompanyCode(companyInfo.getCompanyCode());
        enterpriseTechnology.setTechnologyCode(taskInfoMapper.generateTaskCode("QYJS"));
        // 设置基础信息
        LoginUser loginUser = getLoginUser();
        enterpriseTechnology.createBaseInfo();
        enterpriseTechnology.setCreator(loginUser.getUsername());
        enterpriseTechnology.setCreatorId(loginUser.getUserId());
        boolean success = enterpriseTechnologyService.save(enterpriseTechnology);
        if (success) {
            log.info("新增企业技术成功，技术名称：{}，ID：{}", enterpriseTechnology.getTechName(), enterpriseTechnology.getId());
            return R.success(enterpriseTechnology.getId());
        } else {
            log.error("新增企业技术失败，技术名称：{}", enterpriseTechnology.getTechName());
            return R.error("新增失败");
        }
    }

    @ApiOperation("修改企业技术")
    @PostMapping("/update")
    @PreAuthorize("@ss.hasPermi('business:companyTechnology')")
    public R<Long> update(@Valid @RequestBody EnterpriseTechnology enterpriseTechnology) {
        if (enterpriseTechnology.getId() == null) {
            return R.error("ID不能为空");
        }
        LoginUser loginUser = getLoginUser();
        // 设置更新信息
        enterpriseTechnology.updateBaseInfo();
        enterpriseTechnology.setUpdater(loginUser.getUsername());
        enterpriseTechnology.setUpdaterId(loginUser.getUserId());
        boolean success = enterpriseTechnologyService.updateById(enterpriseTechnology);
        if (success) {
            log.info("修改企业技术成功，ID：{}", enterpriseTechnology.getId());
            return R.success(enterpriseTechnology.getId());
        } else {
            log.error("修改企业技术失败，ID：{}", enterpriseTechnology.getId());
            return R.error("修改失败");
        }
    }

    @ApiOperation("删除企业技术")
    @GetMapping("/delete")
    @PreAuthorize("@ss.hasPermi('business:companyTechnology')")
    public R<?> delete(Long id) {
        if (id == null) {
            return R.error("ID不能为空");
        }
        EnterpriseTechnology technology = enterpriseTechnologyService.getById(id);
        technology.setIsDel(1);
        LoginUser loginUser = getLoginUser();
        // 设置更新信息
        technology.updateBaseInfo();
        technology.setUpdater(loginUser.getUsername());
        technology.setUpdaterId(loginUser.getUserId());
        boolean success = enterpriseTechnologyService.updateById(technology);
        if (success) {
            log.info("删除企业技术成功，ID：{}", id);
            enterpriseTechnologyGovClient.deleteById(technology.getTechnologyCode(), getLoginUser().getCompanyId());
            return R.success("删除成功");
        } else {
            log.error("删除企业技术失败，ID：{}", id);
            return R.error("删除失败");
        }
    }

    @ApiOperation("上报企业技术")
    @GetMapping("/report")
    @PreAuthorize("@ss.hasPermi('business:companyTechnology')")
    public R<?> report(Long id) {
        if (id == null) {
            return R.error("ID不能为空");
        }
        EnterpriseTechnology technology = new EnterpriseTechnology();
        technology.setId(id);
        technology.setReportStatus(1); // 1表示已上报
        technology.setReportTime(LocalDateTime.now());
        technology.updateBaseInfo();
        boolean success = enterpriseTechnologyService.updateById(technology);
        //todo:创建流程,推送政府端
        if (success) {
            log.info("上报企业技术成功，ID：{}", id);
            enterpriseTechnologyService.submitFlow(id, getLoginUser());
            return R.success("上报成功");
        } else {
            log.error("上报企业技术失败，ID：{}", id);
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
    @PreAuthorize("@ss.hasPermi('business:companyTechnology')")
    public R<Void> submitFlowId(@RequestParam("id") Long id) {
        return enterpriseTechnologyService.submitFlow(id, getLoginUser());
    }


    @PostMapping("/approveNotify")
    @Log(title = "任务流程审批回调", businessType = OperateType.OTHER)
    @ApiOperation("任务流程审批回调")
    public R<Void> approveNotify(@RequestBody @Valid ApproveNotifyReq approveNotifyReq) {
        return enterpriseTechnologyService.approveNotify(approveNotifyReq);
    }
}