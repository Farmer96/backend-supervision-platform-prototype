package io.boot.fast.web.controller.business;

import io.boot.fast.api.government.model.req.CompanyFlowConfigSubmitReq;
import io.boot.fast.api.government.model.res.FlowCustomConfigRes;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.AppTypeEnum;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.feign.client.FlowCustomConfigSupportClient;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;

@Slf4j
@RestController
@Api(tags = "自定义流程配置")
@RequestMapping("/business/flow")
public class FlowCustomConfigController extends BaseController {

    @Resource
    private FlowCustomConfigSupportClient flowCustomConfigSupportClient;


    @ApiOperation("自定义流程配置列表")
    @GetMapping("/list")
    public R<PageResult<FlowCustomConfigRes>> list() {
        if (getLoginUser().getCompanyId() == null) {
            return R.success(PageResult.of(new ArrayList<>()));
        }
        return flowCustomConfigSupportClient.getFlowConfigList(AppTypeEnum.COMPLIANCE.getCode(),getLoginUser().getCompanyId());
    }

    @PostMapping("/submit")
    @ApiOperation("企业端提交流程配置")
    @Log(title = "企业端流程配置", businessType = OperateType.UPDATE)
    public R<Void> submitCompanyFlowConfig(@RequestBody CompanyFlowConfigSubmitReq submitReq) {
        LoginUser loginUser = getLoginUser();
        submitReq.setCompanyId(loginUser.getCompanyId());
        submitReq.setCompanyName(loginUser.getCompanyName());
//        submitReq.setCompanyCode(loginUser.getCompanyCode());
        submitReq.setCreator(loginUser.getUsername());
        submitReq.setCreatorId(loginUser.getUserId());
        return flowCustomConfigSupportClient.submitCompanyFlowConfig(submitReq);
    }
}
