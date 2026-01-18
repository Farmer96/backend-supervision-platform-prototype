package io.boot.fast.web.controller.business;

import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.dao.domain.entity.FlowType;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.service.IFlowTypeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Slf4j
@RestController
@RequestMapping("/business/flowType")
@Api(tags = "流程类型管理")
public class FlowTypeController extends BaseController {

    @Autowired
    private IFlowTypeService flowTypeService;

    @PostMapping("/save")
    @ApiOperation("保存流程类型")
    @PreAuthorize("@ss.hasPermi('business:flowType')")
    @Log(title = "流程类型", businessType = OperateType.INSERT)
    public R<Void> saveFlowType(@RequestBody FlowType flowType) {
        LoginUser loginUser = getLoginUser();
        flowType.setCreateTime(LocalDateTime.now());
        flowType.setCreator(loginUser.getUsername());
        flowType.setCreatorId(loginUser.getUserId());
        boolean success = flowTypeService.save(flowType);
        return success ? R.success() : R.error("保存失败");
    }

    @PostMapping("/update")
    @ApiOperation("更新流程类型")
    @PreAuthorize("@ss.hasPermi('business:flowType')")
    @Log(title = "流程类型", businessType = OperateType.UPDATE)
    public R<Void> updateFlowType(@RequestBody FlowType flowType) {
        boolean success = flowTypeService.updateById(flowType);
        return success ? R.success() : R.error("更新失败");
    }

    @PostMapping("/enable/{id}")
    @ApiOperation("启用流程类型")
    @PreAuthorize("@ss.hasPermi('business:flowType')")
    @Log(title = "流程类型", businessType = OperateType.UPDATE)
    public R<Void> enableFlowType(@PathVariable Long id) {
        return flowTypeService.enableFlowType(id);
    }

    @PostMapping("/disable/{id}")
    @ApiOperation("禁用流程类型")
    @PreAuthorize("@ss.hasPermi('business:flowType')")
    @Log(title = "流程类型", businessType = OperateType.UPDATE)
    public R<Void> disableFlowType(@PathVariable Long id) {
        return flowTypeService.disableFlowType(id);
    }

    @GetMapping("/page")
    @ApiOperation("分页查询流程类型列表")
    @PreAuthorize("@ss.hasPermi('business:flowType')")
    public R<PageResult<FlowType>> getFlowTypePage(FlowType flowType) {
        startPage();
        return flowTypeService.getFlowTypePage(flowType);
    }
}
