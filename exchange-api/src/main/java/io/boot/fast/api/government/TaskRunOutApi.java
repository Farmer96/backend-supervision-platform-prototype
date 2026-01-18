package io.boot.fast.api.government;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import io.boot.fast.api.government.model.TaskRunOutReportBody;
import io.boot.fast.common.domain.R;

public interface TaskRunOutApi {
 /**
     * 出境日志上报
     */
    @PostMapping("/business/taskRunOutInfo/taskRunOutPush")
    R<Boolean> taskRunOutPush(@RequestBody @Valid TaskRunOutReportBody body);
}
