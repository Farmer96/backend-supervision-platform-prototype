package io.boot.fast.api.company;

import io.boot.fast.api.company.model.TaskErrorAppealNotifyBody;
import io.boot.fast.common.domain.R;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author qq
 */
public interface TaskErrorAppealNotifyApi {

    /**
     * 异常申诉通知
     */
    @PostMapping("/exchange/company/event-appeal-notify")
    R<Boolean> appealNotify(@Validated @RequestBody TaskErrorAppealNotifyBody body);

}
