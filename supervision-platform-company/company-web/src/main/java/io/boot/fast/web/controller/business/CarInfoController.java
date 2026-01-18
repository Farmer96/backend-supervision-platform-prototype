package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.boot.fast.api.company.CarListApi;
import io.boot.fast.api.company.model.CarListResult;
import io.boot.fast.common.annotation.Log;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.common.enums.OperateType;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.poi.ExcelUtil;
import io.boot.fast.dao.domain.entity.CarInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ICarInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author qq
 */
@RestController()
@Api(tags = "车辆数据")
public class CarInfoController extends BaseController implements CarListApi {

    @Resource
    private ICarInfoService carInfoService;

    /**
     * 车辆列表
     */
    @GetMapping("/business/car-info/list")
    @ApiOperation("获取车辆列表")
    //@PreAuthorize("@ss.hasPermi('business:car-info')")
    public R<PageResult<CarInfo>> list(String vin) {
        startPage();
        LambdaQueryWrapper<CarInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeLeft(StringUtils.isNotNull(vin), CarInfo::getCarVin, vin);
        wrapper.eq(CarInfo::getIsDel, DeleteStatus.ACTIVE.getCode());
        List<CarInfo> list = carInfoService.list(wrapper);
        return toPage(list);
    }

    /**
     * 导入车辆
     */
    @Log(title = "管理车辆", businessType = OperateType.IMPORT)
    @PostMapping("/business/car-info/importData")
   // @PreAuthorize("@ss.hasPermi('business:car-info')")
    @ApiOperation("导入车辆")
    public R<String> importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<CarInfo> util = new ExcelUtil<>(CarInfo.class);
        List<CarInfo> carInfoList = util.importExcel(file);
        String operName = getUsername();
        return R.success(carInfoService.importCarList(carInfoList, operName));
    }

    @GetMapping("/business/car-info/importTemplate")
    @ApiOperation("模板下载")
    public R<String> importTemplate(HttpServletResponse response, HttpServletRequest request) {
        ExcelUtil<CarInfo> util = new ExcelUtil<>(CarInfo.class);
        return util.importTemplateExcel("车辆数据");
    }

    /**
     * 根据车辆编号获取详细信息
     */
    @GetMapping("/business/car-info/{carId}")
    @ApiOperation("根据车辆编号获取详细信息")
    //@PreAuthorize("@ss.hasPermi('business:car-info')")
    public R<?> getInfo(@PathVariable(value = "carId") Long carId) {
        return R.success(carInfoService.getById(carId));
    }

    /**
     * 新增车辆
     */
    @Log(title = "车辆管理", businessType = OperateType.INSERT)
    @PostMapping("/business/car-info")
    @ApiOperation("新增车辆")
    //@PreAuthorize("@ss.hasPermi('business:car-info')")
    public R<Integer> add(@Validated @RequestBody CarInfo carInfo) {
        carInfo.setCreator(getUsername());
        carInfo.setCreatorId(getUserId());
        return carInfoService.add(carInfo);
    }

    /**
     * 修改车辆
     */
    @Log(title = "车辆管理", businessType = OperateType.UPDATE)
    @PutMapping("/business/car-info")
    @ApiOperation("修改车辆")
    //@PreAuthorize("@ss.hasPermi('business:car-info')")
    public R<?> edit(@Validated @RequestBody CarInfo carInfo) {
        carInfo.setUpdater(getUsername());
        carInfo.setUpdaterId(getUserId());
        carInfoService.edit(carInfo);
        return R.success();
    }

    /**
     * 删除车辆
     */
    @Log(title = "车辆管理", businessType = OperateType.DELETE)
    @DeleteMapping("/business/car-info/{carIds}")
    @ApiOperation("删除车辆")
   // @PreAuthorize("@ss.hasPermi('business:car-info')")
    public R<?> remove(@PathVariable Long[] carIds) {
        return  carInfoService.delete(carIds);
    }

    @Override
    public R<List<CarListResult>> carList() {
        return R.success(carInfoService.carList());
    }

    @GetMapping("/business/car-info/setCollectStatusByVim")
    @ApiOperation("更新车辆的收集状态")
    public R<Void> setCollectStatusByVim(@RequestParam("collectStatus") Integer collectStatus, @RequestParam("carVimList") String... carVimList) {
        Set<String> carVimSet = new HashSet<>(Arrays.asList(carVimList));
        if (CollectionUtils.isEmpty(carVimSet)) {
            return R.success();
        }
        return carInfoService.setCollectStatusByVim(carVimSet, collectStatus);
    }

    @Override
    @GetMapping("/business/car-info/setCollectStatusByGov")
    @ApiOperation("更新车辆的收集状态-内部使用")
    public R<Void> setCollectStatusByGov(@RequestParam("collectStatus") Integer collectStatus, @RequestParam("carVimList") String... carVimList) {
        Set<String> carVimSet = new HashSet<>(Arrays.asList(carVimList));
        if (CollectionUtils.isEmpty(carVimSet)) {
            return R.success();
        }
        return carInfoService.setCollectStatusByGov(carVimSet, collectStatus);
    }

    
}
