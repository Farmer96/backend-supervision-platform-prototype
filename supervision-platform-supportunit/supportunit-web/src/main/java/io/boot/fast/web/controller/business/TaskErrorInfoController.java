package io.boot.fast.web.controller.business;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.company.model.req.TaskErrorInfoReq;
import io.boot.fast.api.supportunit.TaskErrorInfoSupportApi;
import io.boot.fast.common.domain.R;
import io.boot.fast.common.enums.TaskErrorClass;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.dao.domain.entity.TaskErrorInfo;
import io.boot.fast.framework.web.controller.BaseController;
import io.boot.fast.services.service.ITaskErrorInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@RestController
@Api(tags = "审查预警表")
@RequestMapping("/business/taskErrorInfo")
public class TaskErrorInfoController  extends BaseController implements TaskErrorInfoSupportApi {

    @Autowired
    private ITaskErrorInfoService iTaskErrorInfoService;

    @Override
    @ApiOperation("合规端同步异常信息接口")
    @PostMapping("/syncData")
    public R<?> syncData(List<TaskErrorInfoReq> reqList) {
        return R.success(iTaskErrorInfoService.syncData(reqList));
    }

    @ApiOperation("获取异常类别")
    @GetMapping("/getErrorCategoryList")
    public R<?> getErrorCategoryList(String errorTypeText) {
        List<TaskErrorInfo> list = iTaskErrorInfoService.list(Wrappers.lambdaQuery(TaskErrorInfo.class)
                .ne(TaskErrorInfo::getConfigClass, TaskErrorClass.ERROR_CLASS4.getIntCode())
                .like(StringUtils.isNotBlank(errorTypeText), TaskErrorInfo::getTaskErrorTypeText, errorTypeText));
        List<Map<String, Object>> mapList = list.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(
                                TaskErrorInfo::getTaskErrorType,
                                item -> {
                                    Map<String, Object> map = new HashMap<>();
                                    map.put("key", item.getTaskErrorType());
                                    map.put("value", item.getTaskErrorTypeText());
                                    return map;
                                },
                                (first, second) -> first  // 去重逻辑
                        ),
                        map -> new ArrayList<>(map.values())
                ));
        return R.success(mapList);
    }
}
