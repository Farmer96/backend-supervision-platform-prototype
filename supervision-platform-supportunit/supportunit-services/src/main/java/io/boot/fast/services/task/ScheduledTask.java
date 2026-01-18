package io.boot.fast.services.task;

import io.boot.fast.services.service.IComplianceBusinessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduledTask {

    @Autowired
    private IComplianceBusinessService complianceBusinessService;

    /**
     * 定时批量更新合规业务履约状态
     *
     * @return
     */
    @Scheduled(cron="0 0 1 * * ?")   // 每天早上1点触发
    public void updatePerformanceStatus(){

        System.out.println("定时批量更新履约状态start--------------------------");
        complianceBusinessService.updatePerformanceStatus();
        System.out.println("定时批量更新履约状态end--------------------------");
    }

    /**
     * 定时批量更新合规业务合规状态
     *
     * @return
     */
    @Scheduled(cron="0 15 1 * * ?")   // 每天早上1点15触发
    public void  updateComplianceStatus(){

        System.out.println("定时批量更新合规业务合规状态start--------------------------");
        complianceBusinessService.updateComplianceStatus();
        System.out.println("定时批量更新合规业务合规状态end--------------------------");
    }
}
