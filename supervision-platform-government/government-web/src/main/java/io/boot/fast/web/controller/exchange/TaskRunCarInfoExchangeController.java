package io.boot.fast.web.controller.exchange;

import io.boot.fast.api.government.TaskRunCarInfoApi;
import io.boot.fast.api.government.model.TaskRunCarInfoReportBody;
import io.boot.fast.common.domain.R;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.facade.TaskRunCarInfoExchangeFacade;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author qq
 */
@RestController
@Api(tags = "采集车辆日志数据交换")
public class TaskRunCarInfoExchangeController extends BaseController implements TaskRunCarInfoApi {

    @Resource
    private TaskRunCarInfoExchangeFacade taskRunCarInfoExchangeFacade;

    @Override
    public R<Boolean> report(TaskRunCarInfoReportBody body) {
        return R.success(taskRunCarInfoExchangeFacade.report(getCompanyId(), body));
    }

    @Override
    public R<Boolean> deleteLogCj(Long id)
    {
        return R.success(taskRunCarInfoExchangeFacade.deleteLogCj(getCompanyId(), id));
    }
}
