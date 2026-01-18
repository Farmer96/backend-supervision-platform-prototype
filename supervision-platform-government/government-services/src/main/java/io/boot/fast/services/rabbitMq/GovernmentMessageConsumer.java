package io.boot.fast.services.rabbitMq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.rabbitmq.client.Channel;
import io.boot.fast.api.government.model.TaskErrorBaseReportBody;
import io.boot.fast.api.government.model.TaskRunCarInfoReportBody;
import io.boot.fast.common.config.RabbitConfig;
import io.boot.fast.dao.domain.entity.*;
import io.boot.fast.dao.mapper.TaskErrorBaseMapper;
import io.boot.fast.dao.mapper.TaskRunCarInfoMapper;
import io.boot.fast.services.facade.TaskErrorBaseExchangeFacade;
import io.boot.fast.services.facade.TaskRunCarInfoExchangeFacade;
import io.boot.fast.services.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class GovernmentMessageConsumer {

    @Resource
    private RabbitTemplate rabbitTemplate;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    // Redis Key 前缀: gov:processed:{messageType}:{messageId}
    private static final String IDEMPOTENT_PREFIX = "gov:processed:";
    // Redis 缓存过期时间（小时）
    private static final long EXPIRE_HOURS = 24;

    @Resource
    private TaskRunCarInfoMapper taskRunCarInfoMapper;
    @Resource
    private ITaskRunCompleteService taskRunCompleteService;
    @Resource
    private ITaskRunDestoryService taskRunDestoryService;
    @Resource
    private ITaskRunTransService taskRunTransService;
    @Resource
    private ITaskRunOutService taskRunOutService;
    @Resource
    private ITaskRunSaveService taskRunSaveService;
    @Resource
    private ITaskRunShareService taskRunShareService;
    @Resource
    private ITaskRunUseService taskRunUseService;
    @Resource
    private TaskErrorBaseMapper taskErrorBaseMapper;

    @Resource
    private TaskRunCarInfoExchangeFacade taskRunCarInfoExchangeFacade;

    @Resource
    private TaskErrorBaseExchangeFacade taskErrorBaseExchangeFacade;

    /**
     * 接收采集日志上报消息
     */
    @RabbitListener(queues = RabbitConfig.TASK_RUN_CAR_REPORT_QUEUE)
    public void receiveTaskRunCarReport(String jsonMessage, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        String messageId = null;
        // 采集日志对应的 messageType，需要确保与发送端一致，或者根据业务逻辑定死
        // 这里假设入参json里有 messageType，如果只有 task_run_car_info 一种，可以直接定死
        String currentMessageType = "task_run_car_info";
        try {
            log.info("开始处理采集日志消息");
            JSONObject data = JSON.parseObject(jsonMessage);
            messageId = data.getString("dataId");
            // 如果json里包含messageType则使用json里的，否则使用默认
            if (data.containsKey("messageType")) {
                currentMessageType = data.getString("messageType");
            }

            log.info("政府端接收到采集日志上报消息，消息ID: {}, 类型: {}", messageId, currentMessageType);

            // 1. 检查消息是否已处理（Redis + DB 双重幂等检查）
            if (isMessageProcessed(messageId, currentMessageType)) {
                log.info("消息已处理(幂等命中)，跳过重复处理: {}", messageId);
                // 必须手动ACK，否则消息会死循环
                channel.basicAck(deliveryTag, false);
                return;
            }
            boolean report = false;
            Long companyId = Long.valueOf(data.getString("companyId"));
            switch (currentMessageType) {
                case "task_run_car_info": {
                    // 采集日志（保持原样，使用 ReportBody 和 Facade）
                    TaskRunCarInfoReportBody body = JSONObject.parseObject(jsonMessage, TaskRunCarInfoReportBody.class);
                    report = taskRunCarInfoExchangeFacade.report(companyId, body);
                    break;
                }
                case "task_run_complete_info": {
                    // 完工环节
                    TaskRunCompleteInfo info = JSONObject.parseObject(jsonMessage, TaskRunCompleteInfo.class);
                    info.setCompanyId(companyId);
                    info.setDataId(messageId);
                    report = taskRunCompleteService.save(info);
                    break;
                }
                case "task_run_destory_info": {
                    // 销毁环节 (注意拼写 Destory)
                    TaskRunDestoryInfo info = JSONObject.parseObject(jsonMessage, TaskRunDestoryInfo.class);
                    info.setCompanyId(companyId);
                    info.setDataId(messageId);
                    report = taskRunDestoryService.save(info);
                    break;
                }
                case "task_run_out_info": {
                    // 出库环节
                    TaskRunOutInfo info = JSONObject.parseObject(jsonMessage, TaskRunOutInfo.class);
                    info.setCompanyId(companyId);
                    info.setDataId(messageId);
                    report = taskRunOutService.save(info);
                    break;
                }
                case "task_run_save_info": {
                    // 入库环节
                    TaskRunSaveInfo info = JSONObject.parseObject(jsonMessage, TaskRunSaveInfo.class);
                    info.setCompanyId(companyId);
                    info.setDataId(messageId);
                    report = taskRunSaveService.save(info);
                    break;
                }
                case "task_run_share_info": {
                    // 共享环节
                    TaskRunShareInfo info = JSONObject.parseObject(jsonMessage, TaskRunShareInfo.class);
                    info.setCompanyId(companyId);
                    info.setDataId(messageId);
                    report = taskRunShareService.save(info);
                    break;
                }
                case "task_run_trans_info": {
                    // 运输环节
                    TaskRunTransInfo info = JSONObject.parseObject(jsonMessage, TaskRunTransInfo.class);
                    info.setCompanyId(companyId);
                    info.setDataId(messageId);
                    report = taskRunTransService.save(info);
                    break;
                }
                case "task_run_use_info": {
                    // 使用环节
                    TaskRunUseInfo info = JSONObject.parseObject(jsonMessage, TaskRunUseInfo.class);
                    info.setCompanyId(companyId);
                    info.setDataId(messageId);
                    report = taskRunUseService.save(info);
                    break;
                }
                default:
                    log.warn("未知的业务消息类型: {}", currentMessageType);
                    // 这种情况下建议手动ACK避免死循环，或者根据业务抛出异常
                    channel.basicAck(deliveryTag, false);
                    return;
            }

            if (!report) {
                throw new RuntimeException("保存采集日志到数据库失败: " + messageId);
            }

            // 4. 【新增】业务处理成功后，写入 Redis 标记
            markMessageAsProcessed(messageId, currentMessageType);

            // 5. 确认消息
            channel.basicAck(deliveryTag, false);
            log.info("采集日志处理成功，消息ID: {}", messageId);

        } catch (Exception e) {
            log.error("处理采集日志消息异常，消息ID: {}", messageId, e);
            try {
                // 根据异常类型决定是否重新入队
                channel.basicNack(deliveryTag, false, true);
            } catch (IOException ioException) {
                log.error("拒绝消息失败", ioException);
            }
        }

    }


    /**
     * 接收采集异常上报消息
     */
    @RabbitListener(queues = RabbitConfig.TASK_ERROR_REPORT_QUEUE)
    public void receiveTaskErrorReport(String jsonMessage, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        String messageId = null;
        String currentMessageType = "task_error_base";

        try {
            JSONObject data = JSON.parseObject(jsonMessage);
            messageId = data.getString("dataId");
            if (data.containsKey("messageType")) {
                currentMessageType = data.getString("messageType");
            }

            log.info("政府端接收到采集异常上报消息，消息ID: {}, 类型: {}", messageId, currentMessageType);

            // 1. 检查消息是否已处理（Redis + DB）
            if (isMessageProcessed(messageId, currentMessageType)) {
                log.info("消息已处理(幂等命中)，跳过重复处理: {}", messageId);
                channel.basicAck(deliveryTag, false);
                return;
            }

            // 2. 转换为政府端实体
            TaskErrorBaseReportBody body = JSONObject.parseObject(jsonMessage, TaskErrorBaseReportBody.class);
            Long companyId = Long.valueOf(data.getString("companyId"));

            // 3. 保存到数据库
            Boolean result = taskErrorBaseExchangeFacade.report(companyId, body);
            if (!result) {
                throw new RuntimeException("保存采集异常到数据库失败: " + messageId);
            }

            // 4. 【新增】业务处理成功后，写入 Redis 标记
            markMessageAsProcessed(messageId, currentMessageType);

            // 5. 确认消息
            channel.basicAck(deliveryTag, false);
            log.info("采集异常处理成功，消息ID: {}", messageId);

        } catch (Exception e) {
            log.error("处理采集异常消息异常，消息ID: {}", messageId, e);
            try {
                // 根据异常类型决定是否重新入队
                channel.basicNack(deliveryTag, false, true);
            } catch (IOException ioException) {
                log.error("拒绝消息失败", ioException);
            }
        }
    }

    /**
     * 检查消息是否已处理（幂等性）- Redis优先，DB兜底
     *
     * @param messageId   业务唯一ID
     * @param messageType 表名标识
     */
    private boolean isMessageProcessed(String messageId, String messageType) {
        if (messageId == null || messageType == null) {
            return false;
        }

        // 1. 【第一层拦截】查询 Redis
        String redisKey = IDEMPOTENT_PREFIX + messageType + ":" + messageId;
        Boolean hasKey = stringRedisTemplate.hasKey(redisKey);
        if (hasKey) {
            return true;
        }

        // 2. 【第二层兜底】Redis 没有，查询数据库 (防止 Redis 数据丢失或过期但数据库已存在)
        Integer count = 0;
        try {
            switch (messageType) {
                case "task_run_car_info":
                    count = taskRunCarInfoMapper.selectCount(Wrappers.<TaskRunCarInfo>lambdaQuery().eq(TaskRunCarInfo::getDataId, messageId));
                    break;
                case "task_run_complete_info":
                    count = taskRunCompleteService.count(Wrappers.<TaskRunCompleteInfo>lambdaQuery().eq(TaskRunCompleteInfo::getDataId, messageId));
                    break;
                case "task_run_destory_info":
                    count = taskRunDestoryService.count(Wrappers.<TaskRunDestoryInfo>lambdaQuery().eq(TaskRunDestoryInfo::getDataId, messageId));
                    break;
                case "task_run_out_info":
                    count = taskRunOutService.count(Wrappers.<TaskRunOutInfo>lambdaQuery().eq(TaskRunOutInfo::getDataId, messageId));
                    break;
                case "task_run_save_info":
                    count = taskRunSaveService.count(Wrappers.<TaskRunSaveInfo>lambdaQuery().eq(TaskRunSaveInfo::getDataId, messageId));
                    break;
                case "task_run_share_info":
                    count = taskRunShareService.count(Wrappers.<TaskRunShareInfo>lambdaQuery().eq(TaskRunShareInfo::getDataId, messageId));
                    break;
                case "task_run_trans_info":
                    count = taskRunTransService.count(Wrappers.<TaskRunTransInfo>lambdaQuery().eq(TaskRunTransInfo::getDataId, messageId));
                    break;
                case "task_run_use_info":
                    count = taskRunUseService.count(Wrappers.<TaskRunUseInfo>lambdaQuery().eq(TaskRunUseInfo::getDataId, messageId));
                    break;
                case "task_error_base":
                    count = taskErrorBaseMapper.selectCount(Wrappers.<TaskErrorBase>lambdaQuery().eq(TaskErrorBase::getDataId, messageId));
                    break;
                default:
                    log.warn("未知的消息类型，无法进行DB幂等检查: {}", messageType);
                    return false;
            }
        } catch (Exception e) {
            log.error("DB幂等检查异常，ID: {}, Type: {}", messageId, messageType, e);
            // 数据库查询异常时不视为已处理，让它继续走流程或报错，避免误判
            return false;
        }

        // 3. 【缓存回填】如果数据库查到了，说明 Redis 过期了或者之前没写成功，补写 Redis
        if (count != null && count > 0) {
            log.info("数据库存在但Redis缺失，回填缓存: {}", redisKey);
            markMessageAsProcessed(messageId, messageType);
            return true;
        }

        return false;
    }

    /**
     * 标记消息为已处理（写入 Redis）
     */
    private void markMessageAsProcessed(String messageId, String messageType) {
        try {
            String redisKey = IDEMPOTENT_PREFIX + messageType + ":" + messageId;
            // Value 存 "1" 即可，关键是 Key 和过期时间
            stringRedisTemplate.opsForValue().set(redisKey, "1", EXPIRE_HOURS, TimeUnit.HOURS);
            log.debug("Redis标记消息已处理: {}", redisKey);
        } catch (Exception e) {
            log.error("写入Redis幂等标记失败，ID: {}", messageId, e);
            // 这里吞掉异常，因为业务数据已经入库成功，不要影响主流程
        }
    }

    /**
     * 监听死信队列（用于处理失败的消息）
     */
    @RabbitListener(queues = RabbitConfig.DLX_QUEUE)
    public void processDeadLetterMessage(Object messageObj, Message message) {
        try {
            MessageProperties properties = message.getMessageProperties();
            String originalQueue = (String) properties.getHeaders().get("x-first-death-queue");
            String originalExchange = (String) properties.getHeaders().get("x-first-death-exchange");
            String reason = (String) properties.getHeaders().get("x-first-death-reason");

            String messageBody = new String(message.getBody());
            log.warn("接收到死信队列消息，原队列: {}, 原交换机: {}, 原因: {}, 消息体: {}",
                    originalQueue, originalExchange, reason, messageBody);

            JSONObject data;
            try {
                data = JSON.parseObject(messageBody);
            } catch (Exception e) {
                log.error("死信队列消息解析失败", e);
                return;
            }

            String messageId = data.getString("dataId");
            String messageType = data.getString("messageType");

            recordDeadLetterMessage(messageId, messageType, messageBody, reason, originalQueue);
            sendDeadLetterAlert(messageId, messageType, reason, originalQueue);

        } catch (Exception e) {
            log.error("处理死信队列消息异常", e);
        }
    }

    // --- 辅助方法区 (根据需要实现具体逻辑) ---

    private void recordDeadLetterMessage(String messageId, String messageType, String messageBody,
                                         String reason, String originalQueue) {
        log.error("死信消息记录 - ID: {}, 类型: {}, 原因: {}", messageId, messageType, reason);
    }

    private void sendDeadLetterAlert(String messageId, String messageType, String reason, String originalQueue) {
        log.error("发送死信队列告警 - ID: {}", messageId);
    }
}