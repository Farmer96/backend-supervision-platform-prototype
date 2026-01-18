package io.boot.fast.services.domain.vo;


import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.services.domain.vo.event.EventListVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class TaskErrorEventRes {
    @ApiModelProperty("任务异常基础信息")
    private TaskErrorBaseRes taskErrorBase;

    @ApiModelProperty("关联的事件列表")
    private List<EventListVo> eventList;


}