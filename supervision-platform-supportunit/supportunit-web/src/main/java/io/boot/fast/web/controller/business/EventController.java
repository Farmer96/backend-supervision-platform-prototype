package io.boot.fast.web.controller.business;

import io.boot.fast.common.domain.R;
import io.boot.fast.dao.domain.dto.AppealEventParam;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.facade.UnitEventFacade;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author qq
 */
@RestController
@RequestMapping("/support/event")
@Api(tags = "异常管理")
@PreAuthorize("@ss.hasPermi('business:support:event')")
public class EventController extends BaseController {

    @Resource
    private UnitEventFacade eventFacade;

    @PostMapping("/appeal")
    @ApiOperation("异常申诉")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "日志id", dataTypeClass = Long.class, paramType = "query"),
            @ApiImplicitParam(name = "appealDesc", value = "申诉描述", dataTypeClass = String.class, paramType = "query"),
    })
    public R<Boolean> appealEvent(@RequestBody AppealEventParam appealEventParam) {
        return R.success(eventFacade.appealEvent(appealEventParam.getId(), appealEventParam.getAppealEventParam()));
    }


    @PostMapping("/valid")
    @ApiOperation("异常校验")
    @ApiImplicitParam(name = "id", value = "日志id", dataTypeClass = Long.class, paramType = "query")
    public R<?> validEvent(Long id) {
        //todo
        return R.success();
    }

}
