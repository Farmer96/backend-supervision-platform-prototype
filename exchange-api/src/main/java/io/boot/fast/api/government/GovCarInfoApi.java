package io.boot.fast.api.government;

import io.boot.fast.api.government.model.req.CarInfoReq;
import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;

public interface GovCarInfoApi {

    /**
     * 提交车辆信息
     *
     * @return
     */
    @PostMapping("/business/carInfo/submitCar")
    @ApiOperation("提交车辆信息")
    R<Long> submitCar(@RequestBody @Valid CarInfoReq carInfoReq);

    /**
     * 更新车辆的收集状态
     *
     * @param carVimList    车辆列表
     * @param collectStatus 收集状态,0:关闭,1:开启
     */
    @GetMapping("/business/carInfo/setGovCollectStatusByVim")
    @ApiOperation("更新车辆的收集状态")
    R<Void> setGovCollectStatusByVim(@RequestParam("collectStatus") Integer collectStatus, @RequestParam("carVimList") String... carVimList);
}
