package io.boot.fast.api.government;

import io.boot.fast.api.government.model.req.ElectronicFencePushReq;
import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;

/**
 * 电子围栏接口
 */

public interface ElectronicFenceApi {


    @PostMapping("/business/electronicFence/electronicFencePush")
    @ApiOperation("电子围栏上传接口")
    public R<Void> electronicFencePush(@RequestBody @Valid ElectronicFencePushReq electronicFencePushReq);

    
    @GetMapping("/business/electronicFence/govCloseAllFence")
    @ApiOperation("关闭所有围栏")
    R<Void> closeAllFence(@RequestParam( value = "fenceType", required = false) String fenceType);

    /**
     * 关闭接口
     *
     * @param fenceCode
     * @return
     */
    @GetMapping("/business/electronicFence/govCloseFence")
    @ApiOperation("关闭围栏接口")
    R<Void> closeFence(@RequestParam("fenceCode") String fenceCode);

    /**
     * 开启接口
     *
     * @param fenceCode
     * @return
     */
    @GetMapping("/business/electronicFence/govOpenFence")
    @ApiOperation("开启围栏接口")
    R<Void> openFence(@RequestParam("fenceCode") String fenceCode);
}
