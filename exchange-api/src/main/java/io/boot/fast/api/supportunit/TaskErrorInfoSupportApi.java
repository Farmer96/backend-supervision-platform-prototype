package io.boot.fast.api.supportunit;

import io.boot.fast.api.company.model.req.TaskErrorInfoReq;
import io.boot.fast.common.domain.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public interface TaskErrorInfoSupportApi {

    @ApiOperation("查询异常数据表列表")
    @PostMapping("/business/taskErrorInfo/syncData")
    R<?> syncData(@RequestBody List<TaskErrorInfoReq> reqList);
}
