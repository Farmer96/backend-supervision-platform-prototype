package io.boot.fast.api.supportunit;

import io.boot.fast.api.government.model.req.CompanyTrainingReq;
import io.boot.fast.api.government.model.res.CompanyTrainingRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

public interface CompanyTrainingApi {

    /**
     * 企业获取企业培训列表
     *
     * @param query 查询实体
     * @return
     */
    @PostMapping("/business/companyTraining/selectListRes")
    @ApiOperation("企业获取企业培训列表")
    R<PageResult<CompanyTrainingRes>> selectListRes(@RequestBody CompanyTrainingReq query);

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/business/companyTraining/detailsById")
    @ApiOperation("通过id查询详细信息")
    R<CompanyTrainingRes> detailsById(@RequestParam("id") Long id);

    /**
     * 流程审批回调
     *
     * @return
     */
    @PostMapping("/business/companyTraining/approveNotify")
    @ApiOperation("企业培训流程审批回调")
    R<Void> companyAptitudeNotify(@RequestBody CompanyTrainingRes res);
}
