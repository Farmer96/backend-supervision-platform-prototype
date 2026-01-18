package io.boot.fast.api.government;

import io.boot.fast.api.government.model.res.TaskInfoRes;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import io.boot.fast.api.government.model.res.TaskHgComplanyBusinessRes;
import io.boot.fast.api.government.model.res.TaskHgComplanyRes;
import io.boot.fast.api.government.model.res.TaskHgComplanyTechRes;
import io.swagger.annotations.ApiOperation;
import java.util.List;

public interface TaskHgComplanyApi {

    @GetMapping("/business/taskHgComplanyInfo/getHgComplanyInfo")
    @ApiOperation("获取合规企业列表")
    List<TaskHgComplanyRes> getHgComplanyInfo(@RequestParam("cooperativeCompanyCode") String cooperativeCompanyCode);

    @GetMapping("/business/taskHgComplanyInfo/getHgTaskComplanyBusiness")
    @ApiOperation("获取合规业务列表")
    List<TaskHgComplanyBusinessRes> getHgTaskComplanyBusiness(@RequestParam("complayids") String[]  complayids);

    @GetMapping("/business/taskHgComplanyInfo/getHgTaskComplanyTech")
    @ApiOperation("获取合规技术列表")
    List<TaskHgComplanyTechRes> getHgTaskComplanyTech(@RequestParam("complayids") String[]  complayids,@RequestParam(value = "business", required = false) String[] business);

    @GetMapping("/business/taskHgComplanyInfo/getHgTaskList")
    @ApiOperation("获取任务列表")
    List<TaskInfoRes> getHgTaskInfoList(@RequestParam("busineCode") String busineCode);

}
