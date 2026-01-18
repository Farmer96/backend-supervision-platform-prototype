package io.boot.fast.api.government;

import io.boot.fast.api.government.model.req.PolicyStandardsReq;
import io.boot.fast.api.government.model.res.PolicyStandardsRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

public interface PolicyStandardsApi {

    /**
     * 企业获取政策标准列表
     *
     * @param query 查询实体
     * @return
     */
    @PostMapping("/business/policyStandards/selectListRes")
    @ApiOperation("企业获取政策标准列表")
    R<PageResult<PolicyStandardsRes>> selectListRes(@RequestBody PolicyStandardsReq query);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/business/policyStandards/detailsById")
    @ApiOperation("通过id查询详细信息")
    R<PolicyStandardsRes> detailsById(@RequestParam("id") Long id);
}
