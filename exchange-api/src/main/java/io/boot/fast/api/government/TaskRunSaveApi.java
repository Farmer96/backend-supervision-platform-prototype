package io.boot.fast.api.government;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import io.boot.fast.api.government.model.TaskRunSaveReportBody;
import io.boot.fast.common.domain.R;

public interface TaskRunSaveApi {

    /**
     * 保存日志上报
     */
    @PostMapping("/business/taskRunSaveInfo/taskRunSavePush")
    R<Boolean> taskRunSavePush(@RequestBody @Valid TaskRunSaveReportBody body);
}
