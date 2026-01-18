package io.boot.fast.services.handler;


import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.boot.fast.api.government.model.res.TaskErrorBaseRes;
import io.boot.fast.common.domain.R;
import io.boot.fast.services.domain.res.TaskErrorEventRes;
import io.boot.fast.services.feign.client.TaskErrorBaseClientSup;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskErrBaseCompHandler {

    private final TaskErrorBaseClientSup taskErrorBaseClientSup;

    public List<TaskErrorEventRes> buildTaskErrorEventResList(TaskErrorBaseRes filter) {
        R<Object> userProblems = taskErrorBaseClientSup.getUserProblems(filter);
        if (userProblems == null || CollectionUtils.isEmpty((Collection<?>) userProblems.getData())) {
            return Collections.emptyList();
        }

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // data 本身就是数组，直接转换
        return mapper.convertValue(userProblems.getData(),
                new TypeReference<List<TaskErrorEventRes>>() {});
    }

}
