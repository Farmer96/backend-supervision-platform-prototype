package io.boot.fast.api.government;

import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

public interface TaskErrorInfoApi {

    @GetMapping("/business/taskErrorInfo/selectListByCode")
    @ApiOperation("异常关联数据表列表接口")
    List<TaskErrorInfoRes> selectListByCode(@RequestParam(value = "companyType") String companyType, @RequestParam(required = false, value = "taskErrorCode") String taskErrorCode);
}
