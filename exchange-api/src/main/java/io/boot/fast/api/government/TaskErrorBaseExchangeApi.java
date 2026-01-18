package io.boot.fast.api.government;

import io.boot.fast.api.government.model.TaskErrorBaseAppealBody;
import io.boot.fast.api.government.model.TaskErrorBaseReportBody;
import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.domain.page.PageResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author qq
 */
public interface TaskErrorBaseExchangeApi {

    /**
     * 异常日志上报
     */
    @PostMapping("/exchange/government/event-report")
    R<Boolean> report(@Validated @RequestBody TaskErrorBaseReportBody body);

    /**
     * 异常日志上报
     */
    @PostMapping("/exchange/government/event-appeal")
    R<Boolean> appeal(@Validated @RequestBody TaskErrorBaseAppealBody body);

    /**
     * 异常同步更新
     */
    @PostMapping("/exchange/government/event-sync")
    R<Boolean> syncUpdate(@Validated @RequestBody TaskErrorBaseAppealBody body);


}
