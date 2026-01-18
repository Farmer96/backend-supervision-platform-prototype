package io.boot.fast.api.government;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import io.boot.fast.api.government.model.TaskRunDestoryReportBody;
import io.boot.fast.common.domain.R;

public interface TaskRunDestoryApi {
     /**
     * 销毁日志上报
     */
    @PostMapping("/business/taskRunDestoryInfo/taskRunDestoryPush")
    R<Boolean> taskRunDestoryPush(@RequestBody @Valid TaskRunDestoryReportBody body);
}
