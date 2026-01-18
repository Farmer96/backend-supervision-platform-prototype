package io.boot.fast.api.government;

import io.boot.fast.api.government.model.req.ArchivedReportReq;
import io.boot.fast.api.government.model.res.ArchivedReportRes;
import io.boot.fast.api.government.model.res.ArchivedReportReviewRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

public interface ArchivedReportInfoApi {

    /**
     * 结果上报列表查询
     */
    @PostMapping("/business/archivedReportInfo/selectList")
    R<PageResult<ArchivedReportRes>> selectList(@RequestBody ArchivedReportReq body);

    /**
     * 结果上报详情查询
     */
    @GetMapping("/business/archivedReportInfo/detailsById")
    R<ArchivedReportRes> detail(@RequestParam("id") Long id);


    /**
     * 结果上报详情修改
     */
    @PostMapping("/business/archivedReportInfo/update")
    R<Boolean> update(@RequestBody ArchivedReportReq body);



    @Log(title = "政府审批接口", businessType = OperateType.OTHER)
    @GetMapping("/business/archivedReportInfo/governApproval")
    @ApiOperation("政府审批接口")
    R<Boolean> governApproval(@RequestParam("id") Long id,
                              @RequestParam("governReviewStatus") Integer governReviewStatus,
                              @RequestParam("governReviewResult") String governReviewResult);

    /**
     * 生成归档报告
     */
    @GetMapping("/business/archivedReportInfo/generateReport")
    @ApiOperation("生成审查报告")
    R<Boolean> generateReport();

    /**
     * 暂存整改接口
     *
     * @param reviewRes 删除数据
     * @return 结果
     */
    @ApiOperation("暂存整改接口")
    @PostMapping("/business/archivedReportInfo/temporaryUpdate")
    R<Boolean> temporaryUpdate(@RequestBody @Validated({UpdateGroup.class}) ArchivedReportReviewRes reviewRes);
}
