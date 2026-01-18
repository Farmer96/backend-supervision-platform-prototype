package io.boot.fast.web.controller.endpoint;

import io.boot.fast.common.domain.R;
import io.boot.fast.common.utils.spring.SpringUtils;
import io.boot.fast.dao.domain.entity.CarTaskFenceInfo;
import io.boot.fast.services.domain.model.EndpointRecordBody;
import io.boot.fast.services.domain.model.LoginUser;
import io.boot.fast.services.facade.EndpointFacade;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import static io.boot.fast.services.helper.SecurityUtils.*;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;

/**
 * @author qq
 */
@RestController
@RequestMapping("/endpoint")
@Api(tags = "终端数据接口")
@Slf4j
public class EndpointController {

    @Resource
    private EndpointFacade endpointFacade;

    @Resource(name = "threadPoolTaskExecutor")
    private ThreadPoolTaskExecutor taskExecutor;

    @PostMapping("/record")
    @ApiOperation("日志上报")
    public R<?> record(@Validated @RequestBody EndpointRecordBody body) {
        final LoginUser currentUser = getLoginUser();
        CompletableFuture.runAsync(() -> {
            try {
                // 调用 Facade 的业务逻辑 (这里是你上一轮修改后的 Facade)
                endpointFacade.record(currentUser, body);
            } catch (Exception e) {
                // 异步执行失败，前端已经收到成功了，所以这里只能记录日志
                // 建议：严重错误可以写入一张“重试表”或“异常日志表”
                log.error("异步日志上报处理异常, CarVIN: {}", body.getCarVim(), e);
            }
        }, taskExecutor);

        // 3. 【极速响应】不等业务处理完，直接告诉前端“我收到了”
        return R.success();
    }

    @GetMapping("/endpointLogcj")
    @ApiOperation("采集日志效验")
    public R<Boolean> endpointLogcj(@RequestParam("id") Long id)
    {
        Boolean res = endpointFacade.endpointLogcj(id,getLoginUser());
        if(res)
            return R.success(res);
        else
            return R.error();
    }

    @GetMapping("/deleteLogCj")
    @ApiOperation("采集日志删除")
    public R<Boolean> deleteLogCj(@RequestParam("id") Long id)
    {
        Boolean res = endpointFacade.deleteLogCj(id);
        if(res)
            return R.success();
        else 
            return R.error();
    }

    @GetMapping("/getTaskFenceData")
    @ApiOperation("获取采集围栏数据")
    public R<CarTaskFenceInfo> GetTaskFenceData(@RequestParam("carvin") String carvin) {
        CarTaskFenceInfo carfence = endpointFacade.GetTaskFenceData(carvin);
        if(null == carfence || null == carfence.getFileurl() || carfence.getFileurl().isEmpty()) return R.error("该车辆没有围栏配置");
        return R.success(carfence);
    }
    
    @GetMapping("/getHgSdkConfig")
    @ApiOperation("获取HGSDK配置")
    public R<CarTaskFenceInfo> getHgSdkConfig(@RequestParam("carvin") String carvin) {
        CarTaskFenceInfo carfence = endpointFacade.GetTaskFenceData(carvin);
        if(null == carfence.getFileurl() || carfence.getFileurl().isEmpty()) return R.error("该车辆没有HGSDK配置");
        return R.success(carfence);
    }

    @GetMapping("/CreateCarFencePz")
    @ApiOperation("生成车端的采集围栏配置")
    public R<Boolean> CreateCarFencePz(@RequestParam("carvin") String carvin) throws IOException {
        Boolean res = endpointFacade.GetAllTaskFencePz(carvin);
        return R.success(res);
    }

    @GetMapping("/GetCarFencePzStatus")
    @ApiOperation("获取当天是否有车端配置")
    public R<Boolean> GetCarFencePzStatus() throws IOException {
        Boolean res = endpointFacade.GetCarTaskPzStatus();
        return R.success(res);
    }
}
