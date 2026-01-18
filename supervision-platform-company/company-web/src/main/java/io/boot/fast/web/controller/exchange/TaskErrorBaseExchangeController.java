package io.boot.fast.web.controller.exchange;

import io.boot.fast.api.company.TaskErrorAppealNotifyApi;
import io.boot.fast.api.company.model.TaskErrorAppealNotifyBody;
import io.boot.fast.common.domain.R;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.facade.EventFacade;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author qq
 */
@RestController
public class TaskErrorBaseExchangeController extends BaseController implements TaskErrorAppealNotifyApi {

    @Resource
    private EventFacade eventFacade;


    @Override
    public R<Boolean> appealNotify(TaskErrorAppealNotifyBody body) {
        return R.success(eventFacade.appealNotify(body));
    }
}
