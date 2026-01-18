package io.boot.fast.resttemplate.log;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author qq on 2022/4/26
 */
public class DefaultRestLogRecorder implements RestLogRecorder {

    private static final Logger logger = LoggerFactory.getLogger("api_log");

    @Override
    public void record(RestLog log) {
        logger.info("\n{}请求->{}\n参数->{}\n响应->{}\n耗时->{}ms\n状态->{}\n异常->{}", log.getMethod(), log.getUrl(), log.getRequest(), log.getResponse(), log.getTakeTime(), log.getStatus(), log.getException());
    }
}
