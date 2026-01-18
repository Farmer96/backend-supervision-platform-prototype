package io.boot.fast.services.service.impl;

import io.boot.fast.resttemplate.log.RestLog;
import io.boot.fast.resttemplate.log.RestLogRecorder;
import io.boot.fast.dao.domain.entity.ApiLog;
import io.boot.fast.dao.repository.ApiLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * @author qq on 2022/3/18
 */
@Service
@RequiredArgsConstructor
public class ApiLogWriteService implements RestLogRecorder {

    private final ApiLogRepository apiLogRepository;

    @Override
    public void record(RestLog log) {
        ApiLog apiLog = new ApiLog(log);
        apiLogRepository.save(apiLog);
    }
}
