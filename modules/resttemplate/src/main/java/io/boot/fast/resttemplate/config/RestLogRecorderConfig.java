package io.boot.fast.resttemplate.config;

import io.boot.fast.resttemplate.log.DefaultRestLogRecorder;
import io.boot.fast.resttemplate.log.RestLogRecorder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * @author qq on 2022/4/26
 */
@Configuration
public class RestLogRecorderConfig {

    @Bean
    @Primary
    public RestLogRecorder recorder() {
        return new DefaultRestLogRecorder();
    }
}
