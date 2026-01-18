package io.boot.fast.web.controller.business;

import io.boot.fast.api.government.PolicyCollectionApi;
import io.boot.fast.api.government.model.res.PolicyCollectionRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.dao.domain.dto.PolicyCollectionDto;
import io.boot.fast.dao.domain.entity.PolicyCollection;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.IPolicyCollectionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wzg
 */
@RestController
@Api(tags = "政策收集")
@RequestMapping("/business/policyCollection")
public class PolicyCollectionController extends BaseController implements PolicyCollectionApi {

    @Resource
    private ICompanyInfoService companyInfoService;

    @Resource
    private IPolicyCollectionService policyCollectionService;

    /**
     * 获取政策收集列表
     */
    @GetMapping("/selectList")
    @ApiOperation("获取政策收集列表")
    @PreAuthorize("@ss.hasPermi('business:policyCollection')")
    public R<PageResult<PolicyCollection>> list(PolicyCollectionDto collectionDto) {

        startPage();
        List<PolicyCollection> reslist = policyCollectionService.selectList(collectionDto);
        return toPage(reslist);
    }

    /**
     * 通过id查询政策收集详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询政策收集详细信息")
    @PreAuthorize("@ss.hasPermi('business:policyCollection')")
    public R<PolicyCollection> detailsById(@RequestParam("id") Long id) {
        return R.success(policyCollectionService.detailsById(id));
    }

    @Log(title = "政策收集上传更新", businessType = OperateType.UPDATE)
    @PostMapping("/collectionPush")
    @ApiOperation("政策收集上传更新")
    @Override
    public R<Boolean> collectionPush(@Validated @RequestBody PolicyCollectionRes body)
    {
        return R.success(policyCollectionService.collectionPush(body).isSuccess());
    }

}
