package io.boot.fast.services.task;

import io.boot.fast.common.enums.DeleteStatus;
import io.boot.fast.dao.domain.entity.TaskScheduling;
import io.boot.fast.dao.domain.entity.TaskSchedulingInfo;
import io.boot.fast.services.service.ICompanyInfoService;
import io.boot.fast.services.service.IFlowProcessService;
import io.boot.fast.services.service.impl.TaskSchedulingInfoService;
import io.boot.fast.services.service.impl.TaskSchedulingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledFuture;

@Service
@Log4j2
@RequiredArgsConstructor
public class TaskSchedulerService {
    private final Map<String, ScheduledFuture<?>> scheduledTasks = new ConcurrentHashMap<>();
    private final ThreadPoolTaskScheduler taskScheduler;
    private final TaskSchedulingService taskConfigRepository;
    private final TaskSchedulingInfoService schedulingInfoService;
    private final ICompanyInfoService companyInfoService;
    private final ApplicationContext applicationContext;
    private final IFlowProcessService flowProcessService;
    private static final Logger logger = LoggerFactory.getLogger(TaskSchedulerService.class);
    private final ExecutorService asyncExecutor = Executors.newFixedThreadPool(4);

    @PostConstruct
    public void init() {
        TaskScheduling scheduling = new TaskScheduling();
        scheduling.setStatus(0);
        scheduling.setIsDel(DeleteStatus.DELETED.getCode());
        List<TaskScheduling> activeTasks = taskConfigRepository.selectList(scheduling);
        activeTasks.forEach(this::scheduleTask);
    }

    public void scheduleTask(TaskScheduling config) {
        String taskId = "task_" + config.getId();
        cancelTask(taskId);

        Runnable task = createTaskInstance(config.getTaskClass());
        if (task == null) {
            return;
        }

        ScheduledFuture<?> future = taskScheduler.schedule(
                () -> executeTask(task, config),
                new CronTrigger(config.getCron())
        );

        scheduledTasks.put(taskId, future);
    }

    private void executeTask(Runnable task, TaskScheduling config) {
        try {
            config.setUpdateTime(LocalDateTime.now());
            task.run();
            //config.setStatus(1);
            // 流程回调
            if (config.getTaskType() == 1) {
                asyncProcessNotification(config.getId());
            }else if (config.getTaskType() == 3){
               // companyInfoService.updateCompanyScore();
            }
            //

            config.setLastExecutionStatus("SUCCESS");
            config.setLastExecutionTime(LocalDateTime.now());
        } catch (Exception e) {
            config.setLastExecutionStatus("FAILED: " + e.getMessage());
        } finally {
           // taskConfigRepository.updateById(config);
        }
    }

    private void asyncProcessNotification(Long taskId) {
        asyncExecutor.execute(() -> {
            try {
                TaskSchedulingInfo query = new TaskSchedulingInfo();
                query.setTaskSchedulingId(taskId);
                query.setTaskType(1);
                query.setStatus(0);
                query.setIsDel(DeleteStatus.DELETED.getCode());

                List<TaskSchedulingInfo> schedulingInfoList =
                        schedulingInfoService.selectList(query);

                for (TaskSchedulingInfo info : schedulingInfoList) {
                    // 流程定时回调
                    if (info.getTaskType() == 1){
                        flowProcessService.notify(
                                info.getBusinessId(),
                                info.getBusinessSonId()
                        );
                    }
                }
            } catch (Exception e) {
                logger.error("Flow notification failed for task ID: {}", taskId, e);
            }
        });
    }

    private Runnable createTaskInstance(String className) {
        try {
            Class<?> clazz = Class.forName(className);
            return (Runnable) applicationContext.getBean(clazz);
        } catch (ClassNotFoundException e) {
            log.error("Task class not found: {}", className, e);
        } catch (Exception e) {
            log.error("Failed to create task instance: {}", className, e);
        }
        return null;
    }

    public void cancelTask(String taskId) {
        ScheduledFuture<?> future = scheduledTasks.remove(taskId);
        if (future != null) {
            future.cancel(true);
        }
    }

    public void reloadAllTasks() {
        scheduledTasks.keySet().forEach(this::cancelTask);
        init();
    }
}