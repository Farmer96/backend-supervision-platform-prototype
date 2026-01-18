package io.boot.fast.api.government;

import io.boot.fast.api.government.model.TaskRunCarInfoReportBody;
import io.boot.fast.common.domain.R;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author qq
 */
public interface TaskRunCarInfoApi {

    /**
     * 日志上报
     */
    @PostMapping("/exchange/government/record-report")
    R<Boolean> report(@Validated @RequestBody TaskRunCarInfoReportBody body);

    @DeleteMapping("/exchange/government/delete-report")
    public R<Boolean> deleteLogCj(@RequestParam("id") Long id);
}
