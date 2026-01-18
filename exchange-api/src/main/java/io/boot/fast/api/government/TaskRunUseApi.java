package io.boot.fast.api.government;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import io.boot.fast.api.government.model.TaskRunUseReportBody;
import io.boot.fast.common.domain.R;

public interface TaskRunUseApi {
    /**
     * 使用日志上报
     */
    @PostMapping("/business/taskRunUseInfo/taskRunUsePush")
    R<Boolean> taskRunUsePush(@RequestBody @Valid TaskRunUseReportBody body);
}
