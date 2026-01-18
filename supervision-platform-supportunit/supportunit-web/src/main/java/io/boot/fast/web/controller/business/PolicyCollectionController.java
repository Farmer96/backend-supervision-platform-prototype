package io.boot.fast.web.controller.business;

import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageRequest;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.CompanyType;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.PolicyCollectionDto;
import io.boot.fast.dao.domain.entity.CompanyInfo;
import io.boot.fast.dao.domain.entity.PolicyCollection;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.IPolicyCollectionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@Api(tags = "政策收集表")
@RequestMapping("/business/policyCollection")
public class PolicyCollectionController extends BaseController {

    @Autowired
    IPolicyCollectionService policyCollectionService;

    @Resource
    private ICompanyInfoService companyInfoService;

    @GetMapping("/selectList")
    @ApiOperation("获取政策收集列表")
   // @PreAuthorize("@ss.hasPermi('business:policyCollection')")
    public R<PageResult<PolicyCollection>> selectList(PolicyCollectionDto query)
    {
        startPage();
        query.setServiceCompanyId(getCompanyId());
        List<PolicyCollection> reslist = policyCollectionService.selectList(query);
        return toPage(reslist);
    }



    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
   // @PreAuthorize("@ss.hasPermi('business:policyCollection')")
    public R<PolicyCollection> detailsById(@RequestParam("id") Long id) {
        return R.success(policyCollectionService.detailsById(id));
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "政策收集表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    // @PreAuthorize("@ss.hasPermi('business:policyCollection')")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return policyCollectionService.deleteByIds(ids);
    }

    @Log(title = "政策收集表", businessType = OperateType.UPDATE)
    @ApiOperation("发布")
    @GetMapping("/updateStatus")
    //@PreAuthorize("@ss.hasPermi('business:policyCollection')")
    public R<Boolean> updateBusinessyStatus(@RequestParam("id") Long id) {
        return policyCollectionService.updateStatus(id);
    }


    /**
     * 新增接口
     *
     * @param collection 新增数据
     * @return 结果
     */
    @Log(title = "政策收集表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
   // @PreAuthorize("@ss.hasPermi('business:policyCollection')")
    public R<PolicyCollection> insert(@RequestBody @Validated({InsertGroup.class}) PolicyCollection collection) {
        if (getLoginUser().getCompanyId() == null) {
            return R.error("超管没有企业关联信息，不能添加数据");
        }
        CompanyInfo companyInfo = companyInfoService.selectByCode(getLoginUser().getCooperativeCompanyCode());
        collection.setServiceCompanyName(getLoginUser().getCompanyName());
        collection.setServiceCompanyId(getLoginUser().getCompanyId());
        collection.setCompanyId(companyInfo.getId());
        collection.setCompanyCode(companyInfo.getCompanyCode());
        collection.setCompanyName(companyInfo.getCompanyName());
        collection.setCreateTime(LocalDateTime.now());
        collection.setCreatorId(getUserId());
        collection.setCreator(getUsername());
        collection.setCompanyType(CompanyType.SERVICE.getCode());
        return policyCollectionService.insert(collection);
    }

    /**
     * 修改接口
     *
     * @param collection 删除数据
     * @return 结果
     */
    @Log(title = "政策收集表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
   // @PreAuthorize("@ss.hasPermi('business:policyCollection')")
    public R<PolicyCollection> update(@RequestBody @Validated({UpdateGroup.class}) PolicyCollection collection) {
        collection.setUpdateTime(LocalDateTime.now());
        collection.setUpdaterId(getUserId());
        collection.setUpdater(getUsername());
        return policyCollectionService.update(collection);
    }

}
