package io.boot.fast.services.rabbitMq;

import com.rabbitmq.client.Channel;
import io.boot.fast.common.config.RabbitConfig;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class MessageConsumer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @RabbitListener(queues = RabbitConfig.SIMPLE_QUEUE)
    public void receiveMessage(String message, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long tag) {
        try {
            System.out.println("接收到消息: " + message);
            // 模拟业务异常 (例如：库存不足、网络超时)
            if (!message.contains("12345")) {
                throw new RuntimeException("模拟业务处理失败");
            }
            // TODO: 在这里处理你的业务逻辑，比如保存数据库、发送邮件等
            // 手动确认消息（告诉 RabbitMQ 消息已处理成功）
            channel.basicAck(tag, false);
        } catch (Exception e) {
            System.err.println("消息处理失败，重新入队: " + e.getMessage());
            // 拒绝消息，根据业务情况决定是否重新入队
//            try {
//                channel.basicNack(tag, false, false);
//            } catch (IOException ioException) {
//                ioException.printStackTrace();
//            }
        }
    }



    // 监听死信队列
    @RabbitListener(queues = RabbitConfig.DLX_QUEUE)
    public void replayMessage(String message, Message msg, Channel channel) throws IOException {
        MessageProperties properties = msg.getMessageProperties();
        try {


            // *****************************************
            // 核心修复：重置关键属性，否则消息会立即再次失败
            // *****************************************

            // 1. 重置重试次数 (关键！)
            if (properties.getHeaders().containsKey("retryCount")) {
                properties.getHeaders().put("retryCount", 0);
            }

            // 2. 清除过期时间，防止立即过期
            properties.setExpiration(null);

            // *****************************************
            // 重新发送回业务队列
            // *****************************************
            // 注意：这里使用业务队列的 Routing Key
            rabbitTemplate.convertAndSend(
                    "order.exchange",     // 目标交换机
                    "order.routing.key",  // 目标 Routing Key (必须匹配业务队列的绑定键)
                    message,
                    m -> {
                        // 将重置后的属性复制回去
                        m.getMessageProperties().getHeaders().putAll(properties.getHeaders());
                        return m;
                    }
            );

            // *****************************************
            // 确认死信队列中的消息已处理
            // *****************************************
            channel.basicAck(properties.getDeliveryTag(), false);

            System.out.println("消息已重新投递到业务队列: " + message);

        } catch (Exception e) {
            // 处理异常，防止消息卡在死信队列
            channel.basicNack(properties.getDeliveryTag(), false, false);
        }
    }
}
