package io.boot.fast.api.company;

import io.boot.fast.api.company.model.CooperativeEnterpriseApplyBody;
import io.boot.fast.api.company.model.req.CompanyCountReq;
import io.boot.fast.api.company.model.req.CooperativeEnterpriseApplyReq;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author qq
 */
public interface CooperativeEnterpriseApplyApi {

    /**
     * 查询企业合作申请列表
     *
     * @param enterpriseApplyReq
     * @return
     */
    @PostMapping("/business/enterpriseApply/selectListRes")
    @ApiOperation("合规端查询企业合作申请列表")
    R<PageResult<CooperativeEnterpriseApplyBody>> selectListRes(@RequestBody CooperativeEnterpriseApplyReq enterpriseApplyReq);

    @PostMapping("/business/enterpriseApply/cooperativeApply")
    @ApiOperation("新增企业合作申请")
    R<Boolean> cooperativeApply(@RequestBody @Validated({InsertGroup.class}) CooperativeEnterpriseApplyBody enterpriseApplyBody);

    /**
     * 修改企业合作申请
     *
     * @param enterpriseApplyBody
     */
    @PostMapping("/business/enterpriseApply/update")
    @ApiOperation("修改企业合作申请")
    R<Boolean> update(@RequestBody @Validated({UpdateGroup.class}) CooperativeEnterpriseApplyBody enterpriseApplyBody);

    /**
     * 查询合作申请详情
     *
     * @param serviceCompanyId 服务商ID
     * @param cooperativeCompanyCode 合作企业code
     * @return
     */
    @GetMapping("/business/enterpriseApply/detailsByCompanyCode")
    @ApiOperation("查询合作申请详情")
    R<CooperativeEnterpriseApplyBody> detailsByCompanyCode(@RequestParam("serviceCompanyId") Long serviceCompanyId,
                                                  @RequestParam("cooperativeCompanyCode") String cooperativeCompanyCode);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/business/enterpriseApply/detailsById")
    @ApiOperation("通过id查询详细信息")
    R<CooperativeEnterpriseApplyBody> detailsById(@RequestParam("id") Long id);

    @GetMapping("/business/enterpriseApply/countErrorReview")
    @ApiOperation("统计合规服务商异常数量、技术、业务数量")
    R<CompanyCountReq> companyCount(@RequestParam("companyId") Long companyId);

    @GetMapping("/deleteByServiceCompanyId")
    @ApiOperation("通过服务商ID删除合作申请")
    R<Boolean> deleteByServiceCompanyId(@RequestParam("serviceCompanyIds") Long[] serviceCompanyIds);

}
