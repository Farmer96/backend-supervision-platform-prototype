package io.boot.fast.web.controller.business;

import io.boot.fast.api.government.FlowConfigApi;
import io.boot.fast.api.government.model.req.CompanyFlowConfigSubmitReq;
import io.boot.fast.api.government.model.res.FlowCustomConfigRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.dao.domain.dto.FlowCustomConfigDTO;
import io.boot.fast.dao.domain.entity.FlowCustomConfig;
import io.boot.fast.dao.domain.vo.FlowCustomConfigVO;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.IFlowCustomConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@RestController
@RequestMapping("/business/flowCustomConfig")
@Api(tags = "流程配置管理")
public class FlowCustomConfigController extends BaseController implements FlowConfigApi {

    @Autowired
    private IFlowCustomConfigService flowCustomConfigService;

    @PostMapping("/save")
    @ApiOperation("保存流程配置")
    @Log(title = "流程配置", businessType = OperateType.INSERT)
    @PreAuthorize("@ss.hasPermi('business:flowCustomConfig')")
    public R<Long> saveFlowConfig(@Valid @RequestBody FlowCustomConfigDTO flowCustomConfigDTO) {
        return flowCustomConfigService.saveFlowConfig(flowCustomConfigDTO, getLoginUser());
    }

    @PostMapping("/update")
    @ApiOperation("更新流程配置")
    @PreAuthorize("@ss.hasPermi('business:flowCustomConfig')")
    @Log(title = "流程配置", businessType = OperateType.UPDATE)
    public R<Void> updateFlowConfig(@Valid @RequestBody FlowCustomConfigDTO flowCustomConfigDTO) {
        return flowCustomConfigService.updateFlowConfig(flowCustomConfigDTO, getLoginUser());
    }

    @PostMapping("/delete/{id}")
    @ApiOperation("删除流程配置")
    @PreAuthorize("@ss.hasPermi('business:flowCustomConfig')")
    @Log(title = "流程配置", businessType = OperateType.DELETE)
    public R<Void> deleteFlowConfig(@PathVariable Long id) {
        return flowCustomConfigService.deleteFlowConfig(id);
    }

    @GetMapping("/detail/{id}")
    @ApiOperation("获取流程配置详情")
    @PreAuthorize("@ss.hasPermi('business:flowCustomConfig')")
    public R<FlowCustomConfigVO> getFlowConfigDetail(@PathVariable Long id) {
        return flowCustomConfigService.getFlowConfigDetail(id);
    }

    @GetMapping("/page")
    @ApiOperation("分页查询流程配置列表")
    @PreAuthorize("@ss.hasPermi('business:flowCustomConfig')")
    public R<PageResult<FlowCustomConfigVO>> getFlowConfigPage(FlowCustomConfig flowCustomConfig) {
        startPage();
        return flowCustomConfigService.getFlowConfigPage(flowCustomConfig);
    }


    @GetMapping("/enable/{id}")
    @ApiOperation("启用流程配置")
    @PreAuthorize("@ss.hasPermi('business:flowCustomConfig')")
    @Log(title = "流程配置", businessType = OperateType.UPDATE)
    public R<Void> enableFlowConfig(@PathVariable Long id) {
        return flowCustomConfigService.enableFlowConfig(id, getLoginUser());
    }

    @GetMapping("/disable/{id}")
    @ApiOperation("停用流程配置")
    @Log(title = "流程配置", businessType = OperateType.UPDATE)
    public R<Void> disableFlowConfig(@PathVariable Long id) {
        return flowCustomConfigService.disableFlowConfig(id, getLoginUser());
    }

    @GetMapping("/release/{id}")
    @ApiOperation("发布流程配置")
    @Log(title = "流程配置", businessType = OperateType.UPDATE)
    public R<Void> releaseFlowConfig(@PathVariable Long id) {
        return flowCustomConfigService.releaseFlowConfig(id, getLoginUser());
    }

    @GetMapping("/getFlowConfigList")
    @ApiOperation("根据code获取流程配置")
    @Override
    public R<PageResult<FlowCustomConfigRes>> getFlowConfigList(@RequestParam("typeCode") String typeCode, @RequestParam("companyId") Long companyId) {
        startPage();
        return flowCustomConfigService.getFlowConfigList(typeCode,companyId);
    }

    @Override
    @PostMapping("/submit")
    public R<Void> submitCompanyFlowConfig(@RequestBody CompanyFlowConfigSubmitReq submitReq) {
        return flowCustomConfigService.submitCompanyFlowConfig(submitReq);
    }
}
