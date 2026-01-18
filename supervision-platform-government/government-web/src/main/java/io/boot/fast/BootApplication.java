package io.boot.fast;

import io.boot.fast.common.annotation.EnableCustomConfig;
import java.util.TimeZone;

import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 启动程序
 *
 * @author admin
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@EnableCustomConfig
@EnableScheduling
@EnableRabbit
public class BootApplication {
    public static void main(String[] args) {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Shanghai"));
        System.setProperty("spring.devtools.restart.enabled", "false");
        ConfigurableApplicationContext run = SpringApplication.run(BootApplication.class, args);
        System.out.println("===================");
        System.out.println("启动成功,当前启动环境为:" + String.join(",", run.getEnvironment().getActiveProfiles()));
        System.out.println("===================");
    }
}
