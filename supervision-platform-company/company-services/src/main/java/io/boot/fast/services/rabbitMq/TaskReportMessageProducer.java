package io.boot.fast.services.rabbitMq;

import com.alibaba.fastjson.JSONObject;
import io.boot.fast.common.config.RabbitConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.UUID;

@Component
@Slf4j
public class TaskReportMessageProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 初始化回调函数，确保消息不丢失
     */
    @PostConstruct
    public void init() {
        // 1. 消息发送到 Exchange 的回调
        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            if (ack) {
                // log.info("消息发送到Exchange成功: ID={}", correlationData != null ? correlationData.getId() : "null");
            } else {
                log.error("消息发送到Exchange失败: ID={}, 原因: {}", correlationData != null ? correlationData.getId() : "null", cause);
                // TODO: 这里应该执行重试逻辑或记录到“发送失败表”进行定时任务重传
            }
        });

        // 2. 消息从 Exchange 路由到 Queue 失败的回调 (比如路由键写错)
        rabbitTemplate.setReturnsCallback(returned -> {
            log.error("消息无法路由到队列: Exchange={}, RoutingKey={}, ReplyText={}, Content={}",
                    returned.getExchange(), returned.getRoutingKey(), returned.getReplyText(), returned.getMessage());
            // TODO: 记录告警，这是代码配置错误
        });
    }

    /**
     * 发送采集日志上报消息
     */
    public void sendTaskRunCarReport(JSONObject message) {
        String msgId = UUID.randomUUID().toString();
        // 如果json里有dataId，用它做唯一标识，否则生成一个
        if(message.containsKey("dataId")) {
            msgId = message.getString("dataId");
        }

        CorrelationData correlationData = new CorrelationData(msgId);

        try {
            // log.info("开始发送采集日志消息: {}", msgId);
            String jsonMessage = message.toJSONString();

            rabbitTemplate.convertAndSend(
                    RabbitConfig.TASK_RUN_CAR_REPORT_EXCHANGE,
                    RabbitConfig.TASK_RUN_CAR_REPORT_ROUTING_KEY,
                    jsonMessage,
                    m -> {
                        m.getMessageProperties().setContentType("application/json");
                        m.getMessageProperties().setContentEncoding("UTF-8");
                        return m;
                    },
                    correlationData // 传入 CorrelationData 才能触发 ConfirmCallback
            );
        } catch (Exception e) {
            log.error("发送消息异常, ID: {}", msgId, e);
            // 这里抛出异常，让调用者知道发送失败（如果是异步调用，需要记录日志）
            throw new RuntimeException("消息发送失败", e);
        }
    }

    // sendTaskErrorReport 同理修改，添加 CorrelationData
    public void sendTaskErrorReport(JSONObject message) {
        String msgId = message.getString("dataId");
        CorrelationData correlationData = new CorrelationData(msgId);
        try {
            String jsonMessage = message.toJSONString();
            rabbitTemplate.convertAndSend(
                    RabbitConfig.TASK_ERROR_REPORT_EXCHANGE,
                    RabbitConfig.TASK_ERROR_REPORT_ROUTING_KEY,
                    jsonMessage,
                    m -> {
                        m.getMessageProperties().setContentType("application/json");
                        m.getMessageProperties().setContentEncoding("UTF-8");
                        return m;
                    },
                    correlationData
            );
        } catch (Exception e) {
            log.error("发送异常上报消息失败", e);
            throw new RuntimeException("消息发送失败", e);
        }
    }
}