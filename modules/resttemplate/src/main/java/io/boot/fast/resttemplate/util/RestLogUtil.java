package io.boot.fast.resttemplate.util;

import io.boot.fast.common.utils.spring.SpringUtils;
import io.boot.fast.resttemplate.log.RestLog;
import io.boot.fast.resttemplate.log.RestLogRecorder;
import com.google.common.util.concurrent.ThreadFactoryBuilder;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * @author qq on 2022/4/26
 */
public class RestLogUtil {

    private static final ExecutorService THREAD_POOL = new ThreadPoolExecutor(3, 3,
            0L, TimeUnit.MILLISECONDS,
            new LinkedBlockingQueue<Runnable>(), new ThreadFactoryBuilder().setNameFormat("rest-log-%d").build());

    public static void log(RestLog log) {
        Map<String, RestLogRecorder> recorderMap = SpringUtils.getBeanOfType(RestLogRecorder.class);
        for (RestLogRecorder recorder : recorderMap.values()) {
            THREAD_POOL.execute(() -> {
                recorder.record(log);
            });
        }
    }
}
