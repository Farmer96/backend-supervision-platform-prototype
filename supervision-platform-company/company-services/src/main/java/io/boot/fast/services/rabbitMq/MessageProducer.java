package io.boot.fast.services.rabbitMq;

import io.boot.fast.common.config.RabbitConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MessageProducer {
    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void sendMessage(String message) {
        System.out.println("发送消息: " + message);
        // 参数：交换机名称（空字符串代表默认交换机）、路由键（队列名）、消息内容
        rabbitTemplate.convertAndSend("", RabbitConfig.SIMPLE_QUEUE, message);
    }
}
