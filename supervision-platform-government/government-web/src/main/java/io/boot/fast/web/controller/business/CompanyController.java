package io.boot.fast.web.controller.business;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.boot.fast.api.government.CompanyInfoGovApi;
import io.boot.fast.api.government.model.req.CompanyInfoReq;
import io.boot.fast.api.government.model.res.AptitudeCountRes;
import io.boot.fast.api.government.model.res.CompanyListRes;
import io.boot.fast.api.government.model.res.TaskErrorReviewRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageRequest;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.AptitudeApprovalStatus;
import io.boot.fast.common.enums.CompanyType;
import io.boot.fast.common.enums.CompanyZzType;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.bean.BeanUtils;
import io.boot.fast.dao.domain.dto.AptitudeFlowListParam;
import io.boot.fast.dao.domain.dto.CompanyListDto;
import io.boot.fast.dao.domain.dto.QueryCompanyInfoDto;
import io.boot.fast.dao.domain.entity.CompanyAptitude;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.vo.AptitudeCountVo;
import io.boot.fast.dao.domain.vo.AptitudeFlowListVo;
import io.boot.fast.dao.domain.vo.CompanyListVo;
import io.boot.fast.dao.domain.vo.CompanyStatisticsVo;
import io.boot.fast.file.config.RequireCaptcha;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.vo.company.CompanyOverviewVo;
import io.boot.fast.services.service.ICompanyAptitudeService;
import io.boot.fast.services.service.ICompanyCoefficientConfigService;
import io.boot.fast.services.service.ICompanyInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author qq
 */
@RestController
@Api(tags = "企业管理")
public class CompanyController extends BaseController implements CompanyInfoGovApi {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private ICompanyAptitudeService companyAptitudeService;

    @Resource
    private ICompanyCoefficientConfigService coefficientConfigService;

    @GetMapping("/business/company-info/overview")
    @ApiOperation("获取统计概览")
    @PreAuthorize("@ss.hasPermi('business:company-info')")
    public R<CompanyOverviewVo> overview() {
        return R.success(companyInfoService.overview());
    }

    /**
     * 获取企业列表
     */
    @GetMapping("/business/company-info/list")
    @ApiOperation("获取所有企业列表分页查询")
    @PreAuthorize("@ss.hasPermi('business:company-info')")
    public R<PageResult<CompanyListVo>> pageList(CompanyListDto param) {
        startPage();
        List<CompanyListVo> list = companyInfoService.selectPageList(param);
        return toPage(list);
    }


    /**
     * 企业端获取企业分页列表
     */
    @Override
    @PostMapping("/business/company-info/pageCompanyList")
    @ApiOperation("企业端获取企业分页列表")
    public R<PageResult<CompanyListRes>> pageCompanyList(@RequestBody CompanyInfoReq companyInfoReq) {
        PageRequest pageRequest = new PageRequest();
        pageRequest.setPageSize(companyInfoReq.getPageSize());
        pageRequest.setPageNum(companyInfoReq.getPageNum());
        startPage(pageRequest);
        return companyInfoService.selectPageCompanyList(companyInfoReq);
    }

    /**
     * 通过id查询企业详细信息
     *
     * @param id 主键ID
     * @return
     */
    @Override
    @GetMapping("/business/company-info/detailsCompanyById")
    @ApiOperation("通过id查询企业详细信息")
    public R<CompanyListRes> detailsCompanyById(@RequestParam("id") Long id) {
        CompanyInfo companyInfo = companyInfoService.getById(id);
        CompanyListRes res = new CompanyListRes();
        BeanUtil.copyProperties(companyInfo, res);
        AptitudeCountVo aptitudeCountVo = companyAptitudeService.aptitudeCountByCompanyId(companyInfo.getId());
        AptitudeCountRes countRes = new AptitudeCountRes();
        BeanUtil.copyProperties(aptitudeCountVo, countRes);
        res.setAptitudeCountRes(countRes);
        return R.success(res);
    }

    /**
     * 获取企业列表
     */
    @GetMapping("/business/company-info/listAll")
    @ApiOperation("获取所有企业列表")
    @PreAuthorize("@ss.hasPermi('business:company-info')")
    public R<List<CompanyListVo>> listAll(CompanyListDto param) {
        List<CompanyListVo> list = companyInfoService.selectPageList(param);
        return R.success(list);
    }

    /**
     * 获取企业列表
     */
    @GetMapping("/business/company-info/companyList")
    @ApiOperation("获取车企企业列表")
    public R<List<CompanyInfoReq>> companyList() {
        QueryCompanyInfoDto dto = new QueryCompanyInfoDto();
        dto.setCompanyType(CompanyType.CAR.getCode());

        return R.success(companyInfoService.queryCompanyList(dto)
                .stream()
                .map(info -> {
                    CompanyInfoReq req = new CompanyInfoReq();
                    BeanUtils.copyProperties(info, req);
                    return req;
                })
                .collect(Collectors.toList()));
    }


    /**
     * 获取企业资质列表
     */
    @GetMapping("/business/company-aptitude/list")
    @ApiOperation("获取企业资质列表")
    @ApiImplicitParam(name = "companyId", value = "企业id", dataTypeClass = Long.class, paramType = "query", required = true)
    public R<List<CompanyAptitude>> list(Long companyId) {
        LambdaQueryWrapper<CompanyAptitude> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyAptitude::getCompanyId, companyId);
        wrapper.eq(CompanyAptitude::getAptitudeApprovalStatus, AptitudeApprovalStatus.SUCCEED.getCode());
        List<CompanyAptitude> list = companyAptitudeService.list(wrapper);
        for(CompanyAptitude item : list)
        {
            CompanyZzType zztype = CompanyZzType.GetCodeText(Integer.parseInt(item.getAptitudeType().toString()));
            item.setAptitudeType(zztype.getDictLabel());
        }
        return R.success(list);
    }

    /**
     * 获取企业资质列表
     */
    @GetMapping("/business/company-aptitude/flow-list")
    @ApiOperation("获取企业资质审批列表")
    public R<PageResult<AptitudeFlowListVo>> flowList(AptitudeFlowListParam param) {
        startPage();
        PageResult<AptitudeFlowListVo> resList = companyAptitudeService.flowList(param);
        for(AptitudeFlowListVo item : resList.getList())
        {
            CompanyZzType zztype = CompanyZzType.GetCodeText(Integer.parseInt(item.getAptitudeType().toString()));
            item.setAptitudeTypeText(zztype.getDictLabel());
        }
        return R.success(resList);
    }

    /**
     * 通过id查询企业资质详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/business/company-aptitude/detailsAptitudeById")
    @ApiOperation("通过id查询企业资质详细信息")
    public R<CompanyAptitude> detailsAptitudeById(@RequestParam("id") Long id) {
        return R.success(companyAptitudeService.detailsById(id));
    }

    /**
     * 企业采集开关
     */
    @PostMapping("/business/company-info/switch")
    @ApiOperation("企业采集开关")
    @PreAuthorize("@ss.hasPermi('business:company-info')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "companyId", value = "企业id", dataTypeClass = Long.class, paramType = "query", required = true),
            @ApiImplicitParam(name = "switchStatus", value = "开关", dataTypeClass = Boolean.class, paramType = "query", allowableValues = "true,false", required = true),
    })
    public R<Boolean> switchCompany(@RequestParam Long companyId, @RequestParam Boolean switchStatus) {
        return R.success(companyInfoService.switchCompany(companyId,switchStatus));
    }

    /**
     * 企业采集开关
     */
    @RequireCaptcha
    @PostMapping("/business/company-info/switchAll")
    @ApiOperation("企业采集开关全部")
    @PreAuthorize("@ss.hasPermi('business:company-info')")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "switchStatus", value = "开关", dataTypeClass = Boolean.class, paramType = "query", allowableValues = "true,false", required = true),
    })
    public R<Boolean> switchCompanyAll(@RequestParam Boolean switchStatus) {
        return R.success(companyInfoService.switchCompanyAll(switchStatus));
    }

    @Override
    @PostMapping("/business/company-info/updateCompanyInfoApi")
    public R<String> updateCompanyInfoApi(@RequestBody CompanyInfoReq companyInfoReq) {
        if (companyInfoService.updateCompanyInfoApi(companyInfoReq)){
           return R.success("更新成功");
        }
        return  R.error("更新失败");
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Override
    @Log(title = "企业表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/business/company-info/{ids}")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return companyInfoService.deleteByIds(ids);
    }

    /**
     * 企业数量统计
     */
    @GetMapping("/business/company-info/countStatistics")
    @ApiOperation("企业数量统计")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "year", value = "年份", dataTypeClass = Boolean.class, paramType = "query", required = true),
            @ApiImplicitParam(name = "month", value = "月份", dataTypeClass = Boolean.class, paramType = "query", required = true)
    })
    public R<CompanyStatisticsVo> companyCountStatistics(@RequestParam(value = "year",required = true) Integer year,
                                                    @RequestParam(value = "month",required = true) Integer month) {
        return R.success(companyInfoService.companyCountStatistics(year ,month));
    }

    /**
     * 企业统计图统计
     */
    @GetMapping("/business/company-info/statistics")
    @ApiOperation("企业统计图统计")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "year", value = "年份", dataTypeClass = Boolean.class, paramType = "query", required = true)
    })
    public R<List<CompanyStatisticsVo>> companyStatistics(@RequestParam(value = "year",required = true) Integer year){
        return R.success(companyInfoService.companyStatistics(year ));
    }

    @GetMapping("/business/company-info/calculationCompanyScore")
    @ApiOperation("计算企业异常扣分")
    public R<String> calculationCompanyScore() {
        companyInfoService.calculationCompanyScore();
        return R.success("更新成功");
    }

    @Override
    @PostMapping("/business/company-info/calculationErrorScore")
    @ApiOperation("根据审查预警计算异常扣分")
    public R<Void> calculationErrorScore(TaskErrorReviewRes record, Long companyId) {
        companyInfoService.calculationErrorScore(record, companyId);
        return R.success();
    }

    @Override
    @GetMapping("/business/company-info/calculateAddScore")
    @ApiOperation("根据业务类型企业加分")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "companyId", value = "企业ID", dataTypeClass = Long.class, paramType = "query", required = true),
            @ApiImplicitParam(name = "businessType", value = "业务类型", dataTypeClass = String.class, paramType = "query", required = true),
            @ApiImplicitParam(name = "businessCode", value = "业务code", dataTypeClass = String.class, paramType = "query", required = true)
    })
    public R<Void> calculateAddScore(Long companyId, String businessType, String businessCode) {
        coefficientConfigService.calculateAddScore(companyId, businessType, businessCode);
        return R.success();
    }

    @GetMapping("/business/company-info/updateCompanyScore")
    @ApiOperation("更新企业信誉分")
    public R<String> updateCompanyScore() {
        companyInfoService.updateCompanyScore();
        return R.success("更新成功");
    }

}
