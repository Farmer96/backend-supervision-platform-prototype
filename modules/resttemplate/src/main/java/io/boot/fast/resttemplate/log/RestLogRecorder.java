package io.boot.fast.resttemplate.log;

/**
 * @author qq on 2022/4/26
 */
public interface RestLogRecorder {

    /**
     * 记录请求日志
     *
     * @param log log
     */
    void record(RestLog log);
}
