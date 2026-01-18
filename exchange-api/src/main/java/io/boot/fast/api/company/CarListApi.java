package io.boot.fast.api.company;

import io.boot.fast.api.company.model.CarListResult;
import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author qq
 */
public interface CarListApi {

    /**
     * 企业验证
     */
    @GetMapping("/exchange/company/car-list")
    R<List<CarListResult>> carList();

    /**
     * 更新车辆的收集状态
     *
     * @param carVimList     车辆列表
     * @param collectStatus 收集状态,0:关闭,1:开启
     */
    @GetMapping("/business/car-info/setCollectStatusByGov")
    @ApiOperation("更新车辆的收集状态")
    R<Void> setCollectStatusByGov(@RequestParam("collectStatus") Integer collectStatus, @RequestParam("carVimList") String... carVimList);

}
