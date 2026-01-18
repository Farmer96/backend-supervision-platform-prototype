package io.boot.fast.web.controller.business;

import io.boot.fast.api.government.PolicyStandardsApi;
import io.boot.fast.api.government.model.req.PolicyStandardsReq;
import io.boot.fast.api.government.model.res.PolicyStandardsRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageRequest;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.dto.PolicyStandardsDto;
import io.boot.fast.dao.domain.entity.PolicyStandards;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.IPolicyStandardsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@Api(tags = "政策标准表")
@RequestMapping("/business/policyStandards")
public class PolicyStandardsController extends BaseController implements PolicyStandardsApi {
    @Autowired
    IPolicyStandardsService policyStandardsService;

    @GetMapping("/selectList")
    @ApiOperation("获取政策标准列表")
    @PreAuthorize("@ss.hasPermi('business:policyStandards')")
    public R<PageResult<PolicyStandards>> selectList(PolicyStandardsDto query)
    {
        startPage();
        List<PolicyStandards> reslist = policyStandardsService.selectList(query);
        return toPage(reslist);
    }


    /**
     * 企业获取政策标准列表
     *
     * @param query 查询实体
     * @return
     */
    @Override
    @PostMapping("/selectListRes")
    @ApiOperation("企业获取政策标准列表")
    public R<PageResult<PolicyStandardsRes>> selectListRes(@RequestBody PolicyStandardsReq query)
    {
        PageRequest pageRequest = new PageRequest();
        pageRequest.setPageSize(query.getPageSize());
        pageRequest.setPageNum(query.getPageNum());
        startPage(pageRequest);
        return policyStandardsService.selectListRes(query);
    }

    /**
     * 通过id查询详细信息
     *
     * @param id 主键ID
     * @return
     */
    @Override
    @GetMapping("/detailsById")
    @ApiOperation("通过id查询详细信息")
    public R<PolicyStandardsRes> detailsById(@RequestParam("id") Long id) {
        return R.success(policyStandardsService.detailsById(id,getLoginUser()));
    }

    /**
     * 批量删除数据
     *
     * @param ids 需要删除的主键ID
     * @return 结果
     */
    @Log(title = "政策标准表", businessType = OperateType.DELETE)
    @ApiOperation("批量删除数据")
    @DeleteMapping("/{ids}")
    @PreAuthorize("@ss.hasPermi('business:policyStandards')")
    public R<Void> deleteByIds(@PathVariable("ids") Long[] ids) {
        return policyStandardsService.deleteByIds(ids);
    }

    @Log(title = "政策标准表", businessType = OperateType.UPDATE)
    @ApiOperation("发布")
    @GetMapping("/updateStatus")
    @PreAuthorize("@ss.hasPermi('business:policyStandards')")
    public R<Boolean> updateBusinessyStatus(@RequestParam("id") Long id) {
        return policyStandardsService.updateStatus(id);
    }

    /**
     * 新增接口
     *
     * @param standards 新增数据
     * @return 结果
     */
    @Log(title = "政策标准表", businessType = OperateType.INSERT)
    @ApiOperation("新增接口")
    @PostMapping("/insert")
    @PreAuthorize("@ss.hasPermi('business:policyStandards')")
    public R<PolicyStandards> insert(@RequestBody @Validated({InsertGroup.class}) PolicyStandards standards) {
        standards.setCreateTime(LocalDateTime.now());
        standards.setCreatorId(getUserId());
        standards.setCreator(getUsername());
        standards.setStatus(0);
        return policyStandardsService.insert(standards);
    }

    /**
     * 修改接口
     *
     * @param standards 删除数据
     * @return 结果
     */
    @Log(title = "政策标准表", businessType = OperateType.UPDATE)
    @ApiOperation("修改接口")
    @PostMapping("/update")
    @PreAuthorize("@ss.hasPermi('business:policyStandards')")
    public R<PolicyStandards> update(@RequestBody @Validated({UpdateGroup.class}) PolicyStandards standards) {
        standards.setUpdateTime(LocalDateTime.now());
        standards.setUpdaterId(getUserId());
        standards.setUpdater(getUsername());
        return policyStandardsService.update(standards);
    }

}
