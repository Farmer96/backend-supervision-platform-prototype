package io.boot.fast.web.controller.business;

import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.enums.YesOrNoStatus;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ICarInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@RestController
@Api(tags = "车辆黑名单接口")
@RequestMapping("/business/carBlack")
public class CarBlackController extends BaseController {

    @Autowired
    private ICarInfoService iCarInfoService;


    /**
     * 加入黑名单
     *
     * @param carVimList 车辆列表
     */
    @Log(title = "车辆黑名单", businessType = OperateType.INSERT)
    @GetMapping("/insertBlack")
    @ApiOperation("加入黑名单")
    public R<Void> insertBlack(@RequestParam("carVimList") String... carVimList) {
        Set<String> carVimSet = new HashSet<>(Arrays.asList(carVimList));
        if (CollectionUtils.isEmpty(carVimSet)) {
            return R.success();
        }

        return  iCarInfoService.setCollectStatusByVim(carVimSet, YesOrNoStatus.NO.getCode());
    }

    /**
     * 从黑名单中删除
     *
     * @param carVimList 车辆列表
     */
    @Log(title = "车辆黑名单", businessType = OperateType.DELETE)
    @GetMapping("/deleteBlack")
    @ApiOperation("从黑名单中删除")
    public R<Void> deleteBlack(@RequestParam("carVimList") String... carVimList) {
        Set<String> carVimSet = new HashSet<>(Arrays.asList(carVimList));
        if (CollectionUtils.isEmpty(carVimSet)) {
            return R.success();
        }

        return iCarInfoService.setCollectStatusByVim(carVimSet, YesOrNoStatus.YES.getCode());
    }
}
