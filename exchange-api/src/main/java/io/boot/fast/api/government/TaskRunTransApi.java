package io.boot.fast.api.government;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import io.boot.fast.api.government.model.TaskRunTransReportBody;
import io.boot.fast.common.domain.R;

public interface TaskRunTransApi {
    /**
     * 传输日志上报
     */
    @PostMapping("/business/transRunInfo/taskRunTransPush")
    R<Boolean> taskRunTransPush(@RequestBody @Valid TaskRunTransReportBody body);
}
