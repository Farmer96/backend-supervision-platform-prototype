package io.boot.fast.api.government;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import io.boot.fast.api.government.model.TaskRunCompleteReportBody;
import io.boot.fast.common.domain.R;
import javax.validation.Valid;

public interface TaskRunCompleteApi {
    /**
     * 日志上报
     */
    @PostMapping("/business/completeRunInfo/taskRunCompletePush")
    R<Boolean> taskRunCompletePush(@RequestBody @Valid TaskRunCompleteReportBody body);
}
