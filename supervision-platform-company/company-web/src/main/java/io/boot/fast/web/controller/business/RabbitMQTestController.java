package io.boot.fast.web.controller.business;

import io.boot.fast.common.config.RabbitConfig;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Api(tags = "消息队列测试")
@RequestMapping("/business/rabbitMQTest")
@Slf4j
public class RabbitMQTestController {
    @Autowired
    private RabbitTemplate rabbitTemplate;


    @GetMapping("/sendTest")
    @ApiOperation("自定义消息测试")
    public String sendTest(String message) {
        log.info("开始发送消息 {}", message);
        // 参数：交换机名称（空字符串代表默认交换机）、路由键（队列名）、消息内容
        rabbitTemplate.convertAndSend("", RabbitConfig.SIMPLE_QUEUE, message);
        return message;
    }
}
