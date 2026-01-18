package io.boot.fast.services.task;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataSyncTask implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(DataSyncTask.class);

    @Autowired
    private TaskSchedulerService taskSchedulerService;

    @Override
    public void run() {
        logger.info("审批同步任务开始执行: {}", LocalDateTime.now());
        try {
            // 模拟数据同步逻辑
            Thread.sleep(2000);
            logger.info("审批同步任务执行完成");
        } catch (InterruptedException e) {
            logger.error("审批同步任务被中断", e);
            Thread.currentThread().interrupt();
        }
    }
}