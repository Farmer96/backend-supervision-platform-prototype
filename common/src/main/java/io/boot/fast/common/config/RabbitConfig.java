package io.boot.fast.common.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitConfig {

    // 定义队列名称
    public static final String SIMPLE_QUEUE = "simple_queue";

    // 采集日志上报队列
    public static final String TASK_RUN_CAR_REPORT_QUEUE = "task.run.car.report.queue";
    public static final String TASK_RUN_CAR_REPORT_EXCHANGE = "task.run.car.report.exchange";
    public static final String TASK_RUN_CAR_REPORT_ROUTING_KEY = "task.run.car.report.routing.key";

    // 采集异常上报队列
    public static final String TASK_ERROR_REPORT_QUEUE = "task.error.report.queue";
    public static final String TASK_ERROR_REPORT_EXCHANGE = "task.error.report.exchange";
    public static final String TASK_ERROR_REPORT_ROUTING_KEY = "task.error.report.routing.key";

    // ================= 死信队列配置 =================
    public static final String DLX_QUEUE = "dlx.queue";       // 死信队列名称
    public static final String DLX_EXCHANGE = "dlx.exchange"; // 死信交换机名称

    /**
     * 声明一个队列
     * 参数1：队列名称
     * 参数2：是否持久化（重启后队列还在）
     */
    @Bean
    public Queue simpleQueue() {
        return new Queue(SIMPLE_QUEUE, true);
    }

    /**
     * 采集日志上报交换机
     */
    @Bean
    public DirectExchange taskRunCarReportExchange() {
        return new DirectExchange(TASK_RUN_CAR_REPORT_EXCHANGE, true, false);
    }

    /**
     * 采集日志上报队列
     */
    @Bean
    public Queue taskRunCarReportQueue() {
        // 添加死信队列配置
        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", DLX_EXCHANGE);
        args.put("x-dead-letter-routing-key", "dlx.routing.key");

        return QueueBuilder.durable(TASK_RUN_CAR_REPORT_QUEUE)
                .withArguments(args)
                .build();
    }

    /**
     * 绑定采集日志上报队列
     */
    @Bean
    public Binding taskRunCarReportBinding() {
        return BindingBuilder.bind(taskRunCarReportQueue())
                .to(taskRunCarReportExchange())
                .with(TASK_RUN_CAR_REPORT_ROUTING_KEY);
    }

    /**
     * 采集异常上报交换机
     */
    @Bean
    public DirectExchange taskErrorReportExchange() {
        return new DirectExchange(TASK_ERROR_REPORT_EXCHANGE, true, false);
    }

    /**
     * 采集异常上报队列
     */
    @Bean
    public Queue taskErrorReportQueue() {
        // 添加死信队列配置
        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", DLX_EXCHANGE);
        args.put("x-dead-letter-routing-key", "dlx.routing.key");

        return QueueBuilder.durable(TASK_ERROR_REPORT_QUEUE)
                .withArguments(args)
                .build();
    }

    /**
     * 绑定采集异常上报队列
     */
    @Bean
    public Binding taskErrorReportBinding() {
        return BindingBuilder.bind(taskErrorReportQueue())
                .to(taskErrorReportExchange())
                .with(TASK_ERROR_REPORT_ROUTING_KEY);
    }



    /**
     * 1. 声明死信交换机 (DLX)
     */
    @Bean
    public DirectExchange dlxExchange() {
        return new DirectExchange(DLX_EXCHANGE);
    }

    /**
     * 2. 声明死信队列 (DLQ)
     * 这个队列专门用来存放处理失败的消息
     */
    @Bean
    public Queue dlxQueue() {
        return QueueBuilder.durable(DLX_QUEUE).build();
    }

    /**
     * 3. 将死信队列绑定到死信交换机
     * 路由键通常也叫 dlx.routing.key
     */
    @Bean
    public Binding dlxBinding() {
        return BindingBuilder.bind(dlxQueue()).to(dlxExchange()).with("dlx.routing.key");
    }


    // 1. 定义一个专门接收错误消息的交换机
    @Bean
    public DirectExchange errorMessageExchange() {
        return new DirectExchange("error.direct");
    }

    // 2. 定义一个专门接收错误消息的队列
    @Bean
    public Queue errorQueue() {
        return new Queue("error.queue");
    }

    // 3. 绑定关系
    @Bean
    public Binding errorBinding() {
        return BindingBuilder.bind(errorQueue()).to(errorMessageExchange()).with("error");
    }

    @Bean
    public MessageRecoverer republishMessageRecoverer(RabbitTemplate rabbitTemplate) {
        // 当重试耗尽时，将消息转发到 "dlx.exchange" 交换机，路由键为 "dlx.routing.key"
        return new RepublishMessageRecoverer(rabbitTemplate, "dlx.exchange", "dlx.routing.key");
    }
}
