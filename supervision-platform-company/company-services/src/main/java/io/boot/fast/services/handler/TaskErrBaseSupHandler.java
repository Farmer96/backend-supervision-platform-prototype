package io.boot.fast.services.handler;


import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.dao.domain.dto.EventListParam;
import io.boot.fast.services.domain.vo.TaskErrorEventRes;
import io.boot.fast.services.domain.vo.event.EventListVo;
import io.boot.fast.services.facade.EventFacade;
import io.boot.fast.services.service.ITaskErrorBaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class TaskErrBaseSupHandler {

    private final ITaskErrorBaseService iTaskErrorBaseService;
    private final EventFacade eventFacade;

    /**
     * 外部调用入口：根据 filter 查出 TaskErrorBaseRes，
     * 再查询对应的事件，拼装返回。
     */
    public List<TaskErrorEventRes> buildTaskErrorEventResList(TaskErrorBaseRes filter) {
        List<TaskErrorBaseRes> taskErrorList = iTaskErrorBaseService.selectUnitProblemsList(filter);
        if (CollectionUtils.isEmpty(taskErrorList)) {
            return Collections.emptyList();
        }

        return taskErrorList.stream()
                .map(this::buildOne)
                .collect(Collectors.toList());
    }

    /**
     * 为单个 TaskErrorBaseRes 构建 TaskErrorEventRes
     */
    private TaskErrorEventRes buildOne(TaskErrorBaseRes base) {
        EventListParam param = new EventListParam();
        param.setTaskCode(base.getTaskCode());
        param.setVin(base.getCarVim());

        // 用异常时间作为查询范围
        LocalDateTime errTime = base.getTaskErrorTime();
        param.setStartTime(errTime.minusMinutes(5));
        param.setEndTime(errTime.plusMinutes(5));

        // 以 base.id 作为过滤条件（如果 event 表支持按外键 ID 查）
        param.setIds(Collections.singletonList(base.getId()));

        // 直接查数据库
        List<EventListVo> eventList = eventFacade.getList(param);
        if (eventList == null) {
            eventList = Collections.emptyList();
        }

        TaskErrorEventRes res = new TaskErrorEventRes();
        res.setTaskErrorBase(base);
        res.setEventList(eventList);
        return res;
    }
}
