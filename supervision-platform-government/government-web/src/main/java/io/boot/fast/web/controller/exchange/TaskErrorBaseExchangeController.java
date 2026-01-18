package io.boot.fast.web.controller.exchange;

import io.boot.fast.api.government.TaskErrorBaseExchangeApi;
import io.boot.fast.api.government.model.TaskErrorBaseAppealBody;
import io.boot.fast.api.government.model.TaskErrorBaseReportBody;
import io.boot.fast.common.domain.R;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.facade.TaskErrorBaseExchangeFacade;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author qq
 */
@RestController
@Api(tags = "异常日志数据交换")
public class TaskErrorBaseExchangeController extends BaseController implements TaskErrorBaseExchangeApi {

    @Resource
    private TaskErrorBaseExchangeFacade taskErrorBaseExchangeFacade;

    @Override
    public R<Boolean> report(TaskErrorBaseReportBody body) {
        return R.success(taskErrorBaseExchangeFacade.report(getCompanyId(), body));
    }

    @Override
    public R<Boolean> appeal(TaskErrorBaseAppealBody body) {
        return R.success(taskErrorBaseExchangeFacade.appeal(getCompanyId(), body));
    }

    @Override
    public R<Boolean> syncUpdate(TaskErrorBaseAppealBody body) {
        return R.success(taskErrorBaseExchangeFacade.syncUpdate(getCompanyId(), body));
    }
}
