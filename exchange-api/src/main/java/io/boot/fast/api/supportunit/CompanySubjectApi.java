package io.boot.fast.api.supportunit;

import io.boot.fast.api.government.model.req.CompanySubjectReq;
import io.boot.fast.api.government.model.res.CompanySubjectRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public interface CompanySubjectApi {

    /**
     * 企业获取企业课题列表
     *
     * @param query 查询实体
     * @return
     */
    @PostMapping("/business/companySubject/selectListRes")
    @ApiOperation("企业获取企业课题列表")
    R<PageResult<CompanySubjectRes>> selectListRes(@RequestBody CompanySubjectReq query);


    /**
     * 流程审批回调
     *
     * @return
     */
    @PostMapping("/business/companySubject/approveNotify")
    @ApiOperation("企业课题流程审批回调")
    R<Void> companyAptitudeNotify(@RequestBody CompanySubjectRes res);
}
