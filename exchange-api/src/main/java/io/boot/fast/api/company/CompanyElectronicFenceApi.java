package io.boot.fast.api.company;

import io.boot.fast.api.company.model.req.ApproveNotifyReq;
import io.boot.fast.api.company.model.req.ElectronicFenceReq;
import io.boot.fast.api.government.model.ElectronicFenceBody;
import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import javax.validation.Valid;


public interface CompanyElectronicFenceApi {

    @PostMapping("/business/electronicFence/approveNotify")
    @ApiOperation("流程审批回调")
    R<Void> approveNotify(@RequestBody @Valid ApproveNotifyReq approveNotifyReq);

    @PostMapping("/business/electronicFence/downGovFenceList")
    @ApiOperation("政府下发围栏回调")
    R<Void> downGovFenceList(@RequestBody @Valid List<ElectronicFenceReq> govfences);
    
    @GetMapping("/business/electronicFence/closeAllFence")
    @ApiOperation("关闭所有围栏")
    R<Void> closeAllFence(@RequestParam( value = "fenceType", required = false) String fenceType);


    @GetMapping("/business/electronicFence/closeAllFenceWithoutCaptcha")
    @ApiOperation("关闭所有围栏")
    R<Void> closeAllFenceWithoutCaptcha(@RequestParam( value = "fenceType", required = false) String fenceType);

    /**
     * 关闭接口
     *
     * @param fenceCode
     * @return
     */
    @GetMapping("/business/electronicFence/closeFenceByGov")
    @ApiOperation("关闭围栏接口")
    R<Void> closeFenceByGov(@RequestParam("fenceCode") String fenceCode);

    /**
     * 开启接口
     *
     * @param fenceCode
     * @return
     */
    @GetMapping("/business/electronicFence/openFenceByGov")
    @ApiOperation("开启围栏接口")
    R<Void> openFenceByGov(@RequestParam("fenceCode") String fenceCode);

    /**
     * 电子围栏有效时间设置
     *
     * @param electronicFenceBody
     * @return
     */
    @PostMapping("/business/electronicFence/validTimeSetting")
    @ApiOperation("电子围栏有效时间设置")
    R<Boolean> validTimeSetting(@RequestBody @Valid ElectronicFenceBody electronicFenceBody);
    
}
