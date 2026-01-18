package io.boot.fast.api.government;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import io.boot.fast.api.government.model.TaskRunShareReportBody;
import io.boot.fast.common.domain.R;

public interface TaskRunShareApi {
 /**
     * 共享日志上报
     */
    @PostMapping("/business/taskRunShareInfo/taskRunSharePush")
    R<Boolean> taskRunSharePush(@RequestBody @Valid TaskRunShareReportBody body);
}
