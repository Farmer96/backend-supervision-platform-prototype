package io.boot.fast.services.task;

import io.boot.fast.services.service.ICompanyInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataSyncCompanyScoreTask implements Runnable {
    private static final Logger logger = LoggerFactory.getLogger(DataSyncCompanyScoreTask.class);

    @Autowired
    private TaskSchedulerService taskSchedulerService;
    @Autowired
    private ICompanyInfoService companyInfoService;
    @Override
    public void run() {
        logger.info("企业信誉分任务开始执行: {}", LocalDateTime.now());
        try {
            // 模拟数据同步逻辑
            Thread.sleep(2000);
            companyInfoService.updateCompanyScore();
            logger.info("企业信誉分任务同步任务执行完成");
        } catch (InterruptedException e) {
            logger.error("企业信誉分任务同步任务被中断", e);
            Thread.currentThread().interrupt();
        }
    }
}