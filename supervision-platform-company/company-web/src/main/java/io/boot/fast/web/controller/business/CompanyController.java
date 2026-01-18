package io.boot.fast.web.controller.business;

import io.boot.fast.api.company.model.req.CooperativeEnterpriseApplyReq;
import io.boot.fast.api.government.model.CompanyRegisterResult;
import io.boot.fast.api.government.model.req.CompanyInfoReq;
import io.boot.fast.api.government.model.res.CompanyListRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.AptitudeReportStatus;
import io.boot.fast.common.enums.CompanyType;
import io.boot.fast.common.enums.CooperationStatus;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.CompanyAptitudeDto;
import io.boot.fast.dao.domain.dto.CompanyListDto;
import io.boot.fast.dao.domain.entity.CompanyAptitude;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.CooperativeEnterpriseApply;
import io.boot.fast.dao.domain.vo.CompanyListVo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.vo.company.CompanyAptitudeListVo;
import io.boot.fast.services.feign.client.CompanyInfoClient;
import io.boot.fast.services.service.ICompanyAptitudeService;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.ICooperativeEnterpriseApplyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author qq
 */
@RestController
@Api(tags = "企业及企业资质")
public class CompanyController extends BaseController {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private ICompanyAptitudeService companyAptitudeService;

    @Resource
    private CompanyInfoClient companyInfoClient;

    @Autowired
    private ICooperativeEnterpriseApplyService enterpriseApplyService;

    @ApiOperation("企业资质列表")
    @GetMapping("/business/company-aptitude")
    @PreAuthorize("@ss.hasPermi('business:company-aptitude')")
    public R<PageResult<CompanyAptitudeListVo>> pageList(CompanyAptitudeDto aptitudeDto) {
        startPage();
        return R.success(companyAptitudeService.pageList(aptitudeDto));
    }

    @Log(title = "企业-资质", businessType = OperateType.INSERT)
    @ApiOperation("新增企业资质")
    @PreAuthorize("@ss.hasPermi('business:company-aptitude')")
    @PostMapping("/business/company-aptitude")
    public R<?> addAptitude(@Validated @RequestBody CompanyAptitude companyAptitude) {
        companyAptitude.setCreator(getUsername());
        companyAptitude.setCreatorId(getUserId());
        companyAptitude.setCompanyId(getLoginUser().getCompanyId());
        companyAptitude.setCompanyCode(getLoginUser().getCompanyCode());
        companyAptitude.setAptitudeReportStatus(AptitudeReportStatus.UNREPORTED.getCode());
        companyAptitude.setAptitudeApprovalStatus("-1");
        companyAptitudeService.add(companyAptitude);
        return R.success();
    }

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/business/company-aptitude/detailsById")
    @ApiOperation("通过id查询企业资质详细信息")
    @PreAuthorize("@ss.hasPermi('business:company-aptitude')")
    public R<CompanyAptitude> detailsById(@RequestParam("id") Long id) {
        return R.success(companyAptitudeService.detailsById(id));
    }

    @Log(title = "企业-资质", businessType = OperateType.UPDATE)
    @ApiOperation("修改企业资质")
    @PreAuthorize("@ss.hasPermi('business:company-aptitude')")
    @PutMapping("/business/company-aptitude")
    public R<?> updateAptitude(@Validated @RequestBody CompanyAptitude companyAptitude) {
        companyAptitude.setCreator(getUsername());
        companyAptitude.setCreatorId(getUserId());
        companyAptitude.setAptitudeReportStatus(null);
        companyAptitudeService.update(companyAptitude);
        return R.success();
    }

    @Log(title = "企业-资质", businessType = OperateType.UPDATE)
    @ApiOperation("资质删除")
    @PreAuthorize("@ss.hasPermi('business:company-aptitude')")
    @DeleteMapping("/business/company-aptitude/{aptitudeId}")
    public R<?> deleteAptitude(@PathVariable("aptitudeId") Long aptitudeId) {
        companyAptitudeService.delete(aptitudeId);
        return R.success();
    }

    @Log(title = "企业-资质", businessType = OperateType.UPDATE)
    @ApiOperation("资质报备")
    @PreAuthorize("@ss.hasPermi('business:company-aptitude')")
    @PostMapping("/business/company-aptitude/report/{aptitudeId}")
    public R<?> reportAptitude(@PathVariable("aptitudeId") Long aptitudeId) {
        companyAptitudeService.report(aptitudeId);
        return R.success();
    }

    /**
     * 获取企业列表
     */
    @GetMapping("/business/company-info/list")
    @ApiOperation("获取所有企业列表")
    @PreAuthorize("@ss.hasPermi('business:company-info')")
    public R<PageResult<CompanyListVo>> pageList(CompanyListDto param) {
        startPage();
        List<CompanyListVo> list = companyInfoService.selectPageList(param);
        return toPage(list);
    }


    /**
     * 获取合作服务商列表
     */
    @PostMapping("/business/company-info/serviceCompanyList")
    @ApiOperation("获取合作服务商列表")
    @PreAuthorize("@ss.hasPermi('business:serviceCompany')")
    public R<PageResult<CompanyListRes>> serviceCompanyList(@RequestBody CompanyInfoReq req) {
        // 1. 设置业务参数
        req.setCompanyType(CompanyType.SERVICE.getCode());
        CompanyInfo currentCompany = companyInfoService.getCompanyInfo();
        // 防御性编程：检查当前公司信息是否存在
        if (currentCompany == null) {
            return R.error("当前用户公司信息异常");
        }
        req.setCooperativeCompanyCode(currentCompany.getCompanyCode());

        // 2. 第一步查询：获取公司分页列表
        R<PageResult<CompanyListRes>> result = companyInfoClient.pageCompanyList(req);
        PageResult<CompanyListRes> pageData = result.getData();

        // 检查数据是否存在或为空
        if (pageData == null || CollectionUtils.isEmpty(pageData.getList())) {
            return R.success(pageData);
        }

        // 3. 提取公司ID列表，用于精准查询
        List<Long> companyIds = pageData.getList().stream()
                .map(CompanyListRes::getId)
                .collect(Collectors.toList());

        // 4. 第二步查询：只查询与当前页公司相关的申请记录 (关键优化点)
        CooperativeEnterpriseApplyReq applyReq = new CooperativeEnterpriseApplyReq();
        applyReq.setServiceCompanyIds(companyIds); // 假设你的 Service 支持根据 ID 列表查询
        applyReq.setCooperativeCompanyCode(currentCompany.getCompanyCode());
        List<CooperativeEnterpriseApply> coopApplyList = enterpriseApplyService.selectList(applyReq);

        // 5. 构建 Map：公司ID -> 该公司的所有申请列表 (注意是 List<List>)
        Map<Long, List<CooperativeEnterpriseApply>> coopApplyMap = coopApplyList.stream()
                .collect(Collectors.groupingBy(CooperativeEnterpriseApply::getServiceCompanyId));

        // 6. 当前时间 (避免在循环中重复创建)
        LocalDateTime now = LocalDateTime.now();

        // 7. 遍历并填充合作状态
        for (CompanyListRes res : pageData.getList()) {
            List<CooperativeEnterpriseApply> applies = coopApplyMap.get(res.getId());

            // 如果没有申请记录，状态保持默认或设为“未合作”
            if (CollectionUtils.isEmpty(applies)) {
                continue;
            }

            // --- 核心逻辑：遍历所有记录，根据优先级判断状态 ---
            // 假设优先级：进行中(最高) > 待生效(中) > 已过期(最低)
            boolean hasEffective = false;   // 是否存在进行中的
            boolean hasPending = false;    // 是否存在待生效的

            for (CooperativeEnterpriseApply apply : applies) {
                // 判断当前记录的状态
                if (now.isAfter(apply.getStarttime()) && now.isBefore(apply.getEndtime())) {
                    // 进行中 (包含边界情况，具体看业务是 isAfter 还是 isAfterEqual)
                    hasEffective = true;
                    break; // 如果业务规则是只要有一条进行中就是进行中，这里可以直接跳出循环，提升性能
                } else if (now.isBefore(apply.getStarttime())) {
                    // 待生效
                    hasPending = true;
                }
                // 如果是已过期，不需要记录，因为默认状态就是已过期或未合作
            }

            // 根据遍历结果设置最终状态
            if (hasEffective) {
                res.setCooperativeStatus(CooperationStatus.SUCCESS.getIntCode()); // 进行中
            } else if (hasPending) {
                res.setCooperativeStatus(CooperationStatus.PENDING_EFFECT.getIntCode()); // 待生效
            } else {
                res.setCooperativeStatus(CooperationStatus.EXPIRED.getIntCode()); // 全部已过期
            }
        }

        return R.success(pageData);
    }

    /**
     * 通过企业id查询服务商详细信息
     *
     * @param companyId 主键ID
     * @return
     */
    @GetMapping("/business/company-info/detailsServiceById")
    @ApiOperation("通过企业id查询服务商详细信息")
    @PreAuthorize("@ss.hasPermi('business:serviceCompany')")
    public R<CompanyListRes> detailsServiceById(@RequestParam("companyId") Long companyId) {
        return companyInfoClient.detailsCompanyById(companyId);
    }

    /**
     * 新增接口
     *
     * @param companyInfo 新增数据
     * @return 结果
     */
    @Log(title = "企业表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/business/company-info/insert")
    public R<CompanyRegisterResult> insert(@RequestBody @Validated({InsertGroup.class}) CompanyInfo companyInfo) {
        companyInfo.setCreator(getUsername());
        companyInfo.setCreatorId(getUserId());
        companyInfo.setCreateTime(LocalDateTime.now());
        return R.success(companyInfoService.register(companyInfo));
    }

    /**
     * 修改接口
     *
     * @param companyInfo 删除数据
     * @return 结果
     */
    @Log(title = "企业表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/business/company-info/update")
    public R<Boolean> update(@RequestBody @Validated({UpdateGroup.class}) CompanyInfo companyInfo) {
        companyInfo.setUpdater(getUsername());
        companyInfo.setUpdaterId(getUserId());
        companyInfo.setUpdateTime(LocalDateTime.now());
        if (companyInfoService.update(companyInfo)){
            return R.success(true);
        }
        return R.error();
    }

    /**
     * 通过id查询企业详细信息
     *
     * @param companyId 主键ID
     * @return
     */
    @GetMapping("/business/company-info/detailsCompanyById")
    @ApiOperation("通过企业id查询企业详细信息")
    @PreAuthorize("@ss.hasPermi('business:company-info')")
    public R<CompanyInfo> detailsCompanyById(@RequestParam("companyId") Long companyId) {
        return R.success(companyInfoService.detailsById(companyId));
    }

}
