package io.boot.fast.common.config;

import com.alibaba.fastjson.parser.ParserConfig;
import org.springframework.context.annotation.Configuration;

/**
 * @author qq on 2022/8/1
 */
@Configuration
public class FastJsonConfig {

    static {
        //fast json配置
        ParserConfig.getGlobalInstance().setAutoTypeSupport(false);
        ParserConfig.getGlobalInstance().setSafeMode(true);
    }
}
