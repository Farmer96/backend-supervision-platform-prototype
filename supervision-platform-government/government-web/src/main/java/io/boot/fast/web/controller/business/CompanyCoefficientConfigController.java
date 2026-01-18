package io.boot.fast.web.controller.business;

import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.DateUtil;
import io.boot.fast.dao.domain.dto.CompanyScaleCoefficientDto;
import io.boot.fast.dao.domain.entity.CompanyCoefficientConfig;
import io.boot.fast.dao.domain.entity.CompanyScaleCoefficient;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ICompanyCoefficientConfigService;
import io.boot.fast.services.service.ICompanyScaleCoefficientService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@Api(tags = "企业规模系数配置表")
@RequestMapping("/business/coefficientConfig")
public class CompanyCoefficientConfigController extends BaseController {

    @Autowired
    private ICompanyCoefficientConfigService coefficientConfigService;
    @Autowired
    private ICompanyScaleCoefficientService scaleCoefficientService;

    @GetMapping("/getConfigInfo")
    @ApiOperation("查询规模系数配置信息")
   // @PreAuthorize("@ss.hasPermi('business:coefficientConfig')")
    public R<CompanyCoefficientConfig> getConfigInfo() {
        return R.success(coefficientConfigService.details());
    }

    /**
     * 修改企业规模系数配置
     *
     * @param coefficientConfig
     * @return
     */
    @ApiOperation("修改企业规模系数配置")
    @PostMapping("/update/coefficientConfig")
    @Log(title = "修改企业规模系数配置", businessType = OperateType.UPDATE)
    //@PreAuthorize("@ss.hasPermi('business:coefficientConfig')")
    public R<Boolean> updateCoefficientConfig(@RequestBody CompanyCoefficientConfig coefficientConfig) {
        return coefficientConfigService.update(coefficientConfig);
    }

    /**
     * 查询企业当前规模系数列表
     *
     * @return
     */
    @ApiOperation("查询企业当前规模系数列表")
    @GetMapping("/companyScaleCoefficientList")
    // @PreAuthorize("@ss.hasPermi('business:coefficientConfig')")
    public R<PageResult<CompanyScaleCoefficient>> companyScaleCoefficientList(CompanyScaleCoefficientDto coefficient) {
        startPage();
        // 只查询上月数据
        coefficient.setYearMonth(DateUtil.getLastYearMonth());
        List<CompanyScaleCoefficient> list = scaleCoefficientService.selectList(coefficient);
        return toPage(list);
    }

    @GetMapping("/calculateCoefficient")
    @ApiOperation("计算企业规模系数")
    // @PreAuthorize("@ss.hasPermi('business:coefficientConfig')")
    public R<Boolean> calculateCoefficient() {
        coefficientConfigService.calculateCoefficient();
        return R.success();
    }

    @GetMapping("/calculateAddScore")
    @ApiOperation("计算企业加分测试")
    // @PreAuthorize("@ss.hasPermi('business:coefficientConfig')")
    public R<Boolean> calculateAddScore() {
        coefficientConfigService.calculateAddScore(1L,"company_tech","QYJS_20251208_0002");
        return R.success();
    }

}
