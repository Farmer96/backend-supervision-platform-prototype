package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.boot.fast.api.government.model.CompanyRegisterResult;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.AptitudeApprovalStatus;
import io.boot.fast.common.enums.CompanyType;
import io.boot.fast.common.enums.CompanyZzType;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.CompanyCodeValiUtil;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.QueryCompanyInfoDto;
import io.boot.fast.dao.domain.entity.CompanyAptitude;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ICompanyAptitudeService;
import io.boot.fast.services.service.ICompanyInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author wzg
 */
@RestController
@Api(tags = "合规服务商")
@RequestMapping("/business/company-info")
public class CompanyController extends BaseController {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private ICompanyAptitudeService companyAptitudeService;


    /**
     * 获取服务商列表
     */
    @GetMapping("/list")
    @ApiOperation("获取服务商列表")
    @PreAuthorize("@ss.hasPermi('business:company-info')")
    public R<PageResult<CompanyInfo>> list(QueryCompanyInfoDto param) {
        startPage();
        param.setCompanyId(getCompanyId());
        param.setCompanyType(CompanyType.SERVICE.getCode());
        List<CompanyInfo> list = companyInfoService.queryCompanyList(param);
        return toPage(list);
    }

    /**
     * 获取服务商列表
     */
    @GetMapping("/v1/getCompanyDetailInfo")
    @ApiOperation("通过登录用户获取当前企业详情")
    @PreAuthorize("@ss.hasPermi('business:company-info')")
    public R<CompanyInfo> getCompanyDetailInfo() {
        if (getLoginUser().getCompanyId() == null) {
            return R.success(new CompanyInfo());
        }
        CompanyInfo list = companyInfoService.getCompanyDetailInfo(getLoginUser().getCompanyId());
        return R.success(list);
    }


    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
    @PreAuthorize("@ss.hasPermi('business:company-info')")
    public R<CompanyInfo> detailsById(@RequestParam("id") Long id) {
        return R.success(companyInfoService.getById(id));
    }


    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "服务商表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    @PreAuthorize("@ss.hasPermi('business:company-info')")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return companyInfoService.deleteByIds(ids);
    }

    /**
     * 新增接口
     *
     * @param companyInfo 新增数据
     * @return 结果
     */
    @Log(title = "服务商表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    @PreAuthorize("@ss.hasPermi('business:company-info')")
    public R<CompanyRegisterResult> insert(@RequestBody @Validated({InsertGroup.class}) CompanyInfo companyInfo) {
        if (companyInfo.getCompanyCode() != null && !CompanyCodeValiUtil.isValid(companyInfo.getCompanyCode())) {
            return R.error("企业编码格式错误，格式为全大写字母或者数字加大写字母组合");
        }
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
    @Log(title = "服务商表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    @PreAuthorize("@ss.hasPermi('business:company-info')")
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
     * 获取企业资质列表
     */
    @GetMapping("/aptitudeList")
    @ApiOperation("获取服务商资质列表")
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

}
