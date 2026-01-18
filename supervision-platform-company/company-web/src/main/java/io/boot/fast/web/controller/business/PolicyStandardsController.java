package io.boot.fast.web.controller.business;

import io.boot.fast.api.government.model.req.PolicyStandardsReq;
import io.boot.fast.api.government.model.res.PolicyStandardsRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.feign.client.PolicyStandardsClient;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@Api(tags = "政策标准表")
@RequestMapping("/business/policyStandards")
public class PolicyStandardsController extends BaseController {
    @Autowired
    PolicyStandardsClient standardsUnitClient;

    @PostMapping("/selectList")
    @ApiOperation("获取政策标准列表")
    @PreAuthorize("@ss.hasPermi('business:policyStandards')")
    public R<PageResult<PolicyStandardsRes>> selectList(@RequestBody PolicyStandardsReq query)
    {
        return standardsUnitClient.selectListRes(query);
    }

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
    @PreAuthorize("@ss.hasPermi('business:policyStandards')")
    public R<PolicyStandardsRes> detailsById(@RequestParam("id") Long id) {
        return standardsUnitClient.detailsById(id);
    }
}
