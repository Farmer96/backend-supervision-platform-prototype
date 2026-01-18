package io.boot.fast.services.task;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.boot.fast.api.company.model.TaskInfoReq;
import io.boot.fast.common.enums.ProcessStatus;
import io.boot.fast.common.enums.TaskStatusEnum;
import io.boot.fast.common.enums.YesOrNoStatus;
import io.boot.fast.dao.domain.entity.TaskInfo;
import io.boot.fast.dao.mapper.TaskInfoMapper;
import io.boot.fast.services.service.IArchivedReportService;
import io.boot.fast.services.service.ITaskInfoService;
import io.boot.fast.services.service.TaskTimeoutRedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import static io.boot.fast.common.constant.Constants.TASK_OVER_REASON;

@Slf4j
@Component
public class ScheduledTask {

    @Autowired
    private TaskTimeoutRedisService taskTimeoutRedisService;
    @Autowired
    private IArchivedReportService archivedReportService;

    @Autowired
    private ITaskInfoService iTaskInfoService;

    @Autowired
    private TaskInfoMapper taskInfoMapper;

    /**
     * 定时批量生成归档报告
     */
    @Scheduled(cron = "0 0 1 * * 1")   // 每周一早上1点触发
    public void generateUnitReport() {
        System.out.println("定时批量生成归档报告start--------------------------");
        archivedReportService.generateUnitReport();
        archivedReportService.generateCompanyReport();
        System.out.println("定时批量生成归档报告end--------------------------");
    }

    /**
     * 超时任务检测 - 基于Redis
     */
    @Scheduled(cron = "0 */2 * * * ?")
    public void checkTimeoutTasksFromRedis() {
        log.info("开始从Redis检测超时任务");

        // 1. 首先检查Redis中的超时任务
        Set<String> timeoutTaskIds = taskTimeoutRedisService.getTimeoutTaskIds();

        if (!timeoutTaskIds.isEmpty()) {
            log.info("从Redis检测到 {} 个超时任务: {}", timeoutTaskIds.size(), timeoutTaskIds);
            processRedisTimeoutTasks(timeoutTaskIds);
        }

        // 2. 执行数据库兜底检查
        if (shouldRunDatabaseCheck()) {
            log.info("执行数据库兜底检查（超时任务）");
            checkTimeoutTasksFromDatabase();
        }

        log.info("Redis超时任务检测完成");
    }

    /**
     * 检测待开始的任务
     */
    @Scheduled(cron = "0 */2 * * * ?")
    public void checkPendingStartTasks() {
        log.info("开始检测待开始任务");

        // 1. Redis 检查
        Set<String> startTaskIds = taskTimeoutRedisService.getPendingStartTaskIds();

        if (!CollectionUtils.isEmpty(startTaskIds)) {
            processTaskStart(startTaskIds);
        }

        // 2. 数据库兜底检查 (新增逻辑)
        if (shouldRunStartDatabaseCheck()) {
            log.info("执行数据库兜底检查（开始任务）");
            checkPendingStartTasksFromDatabase();
        }
    }

    // ================== 频率控制 ==================

    // 超时任务检查频率控制
    private static final AtomicLong lastDatabaseCheckTime = new AtomicLong(0);
    // 开始任务检查频率控制 (新增独立的原子变量，避免冲突)
    private static final AtomicLong lastStartDatabaseCheckTime = new AtomicLong(0);

    private static final long DATABASE_CHECK_INTERVAL = 10 * 60 * 1000; // 10分钟

    private boolean shouldRunDatabaseCheck() {
        long now = System.currentTimeMillis();
        long lastCheck = lastDatabaseCheckTime.get();
        if (now - lastCheck > DATABASE_CHECK_INTERVAL) {
            return lastDatabaseCheckTime.compareAndSet(lastCheck, now);
        }
        return false;
    }

    // 新增：开始任务的频率判断
    private boolean shouldRunStartDatabaseCheck() {
        long now = System.currentTimeMillis();
        long lastCheck = lastStartDatabaseCheckTime.get();
        if (now - lastCheck > DATABASE_CHECK_INTERVAL) {
            return lastStartDatabaseCheckTime.compareAndSet(lastCheck, now);
        }
        return false;
    }

    // ================== 业务逻辑 ==================

    private void processTaskStart(Set<String> taskIds) {
        List<Long> ids = taskIds.stream().map(Long::valueOf).collect(Collectors.toList());
        List<TaskInfo> tasks = taskInfoMapper.selectBatchIds(ids);
        List<TaskInfoReq> taskInfoReqList = new ArrayList<>();
        // 只有状态是“待进行”的才更新
        tasks.forEach(task -> {
            if (TaskStatusEnum.NOT_PERFORMED.getStatus().equals(task.getStatus())) {
                TaskInfoReq taskInfoReq = new TaskInfoReq();
                task.setStatus(TaskStatusEnum.PERFORMED.getStatus());
                task.setUpdateTime(LocalDateTime.now());
                taskInfoMapper.updateById(task);
                BeanUtils.copyProperties(task, taskInfoReq);
                taskInfoReqList.add(taskInfoReq);
                log.info("任务ID: {} 已自动开始，状态变为进行中", task.getId());

                // 可以在这里通知业务系统或其他操作
            }
            // 从开始队列移除 (无论状态是否变更，只要处理过就移除，防止重复处理)
            taskTimeoutRedisService.removeTaskFromStartQueue(task.getId().toString());
        });
        if (!CollectionUtils.isEmpty(taskInfoReqList)) {
            iTaskInfoService.updateGovTaskInfo(taskInfoReqList);
        }
    }

    /**
     * 新增：数据库兜底检查（开始任务）
     * 查找应该开始但可能不在Redis中的任务
     */
    private void checkPendingStartTasksFromDatabase() {
        try {
            LocalDateTime now = LocalDateTime.now();

            // 查询数据库中应该开始的任务（状态是NOT_PERFORMED，且taskStartTime已过）
            List<TaskInfo> dbPendingTasks = taskInfoMapper.selectList(
                    Wrappers.lambdaQuery(TaskInfo.class)
                            .eq(TaskInfo::getStatus, TaskStatusEnum.NOT_PERFORMED.getStatus())
                            .eq(TaskInfo::getTaskProcessStatus, ProcessStatus.SQTG.getCode())
                            .isNotNull(TaskInfo::getTaskStartTime)
                            .le(TaskInfo::getTaskStartTime, now)
                            .eq(TaskInfo::getIsDel, YesOrNoStatus.NO.getCode())
            );

            if (dbPendingTasks.isEmpty()) {
                log.info("数据库兜底检查（开始任务）：未发现漏掉的任务");
                return;
            }

            log.info("数据库兜底检查（开始任务）：发现 {} 个应该开始的任务", dbPendingTasks.size());

            // 提取ID
            Set<String> taskIds = dbPendingTasks.stream()
                    .map(t -> t.getId().toString())
                    .collect(Collectors.toSet());


            // 直接触发开始逻辑
            processTaskStart(taskIds);

        } catch (Exception e) {
            log.error("数据库兜底检查（开始任务）出错", e);
        }
    }

    /**
     * 数据库兜底检查：查找应该超时但可能不在Redis中的任务
     */
    private void checkTimeoutTasksFromDatabase() {
        try {
            LocalDateTime now = LocalDateTime.now();

            // 查询数据库中应该超时的任务（状态不是END，且taskEndTime已过）
            List<TaskInfo> dbTimeoutTasks = taskInfoMapper.selectList(
                    Wrappers.lambdaQuery(TaskInfo.class)
                            .ne(TaskInfo::getStatus, TaskStatusEnum.END.getStatus())  // 状态不是已结束
                            .isNotNull(TaskInfo::getTaskEndTime)                      // 有结束时间
                            .le(TaskInfo::getTaskEndTime, now)                        // 结束时间已过
                            .eq(TaskInfo::getIsDel, YesOrNoStatus.NO.getCode())        // 未删除
                            .eq(TaskInfo::getTaskProcessStatus, ProcessStatus.SQTG.getCode())
            );

            if (dbTimeoutTasks.isEmpty()) {
                log.info("数据库兜底检查（超时任务）：未发现超时任务");
                return;
            }

            log.info("数据库兜底检查（超时任务）：发现 {} 个可能超时的任务", dbTimeoutTasks.size());

            List<TaskInfoReq> taskInfoReqList = new ArrayList<>();
            int redisAddedCount = 0;
            int processedCount = 0;

            for (TaskInfo task : dbTimeoutTasks) {
                try {
                    // 先检查任务是否已经在Redis中
                    Map<Object, Object> redisTaskInfo = taskTimeoutRedisService.getTaskInfo(task.getId().toString());

                    if (redisTaskInfo == null || redisTaskInfo.isEmpty()) {
                        log.warn("任务ID: {} 应该在Redis中但未找到，重新加入Redis", task.getId());
                        taskTimeoutRedisService.addTaskToTimeoutQueue(task);
                        redisAddedCount++;
                        Thread.sleep(10);
                    }

                    // 再次从Redis检查
                    Set<String> redisCheck = taskTimeoutRedisService.getTimeoutTaskIds();
                    if (redisCheck.contains(task.getId().toString())) {
                        processSingleTimeoutTask(task, now, taskInfoReqList);
                        processedCount++;
                    }

                } catch (Exception e) {
                    log.error("数据库兜底检查处理任务失败, taskId: {}", task.getId(), e);
                }
            }

            if (!taskInfoReqList.isEmpty()) {
                iTaskInfoService.updateGovTaskInfo(taskInfoReqList);
            }

            log.info("数据库兜底检查完成：重新加入Redis {} 个任务，处理 {} 个超时任务",
                    redisAddedCount, processedCount);

        } catch (Exception e) {
            log.error("数据库兜底检查出错", e);
        }
    }

    /**
     * 处理Redis中的超时任务
     */
    private void processRedisTimeoutTasks(Set<String> timeoutTaskIds) {
        List<TaskInfoReq> taskInfoReqList = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        List<List<String>> batches = partitionList(new ArrayList<>(timeoutTaskIds), 50);

        for (List<String> batch : batches) {
            processBatchTimeoutTasks(batch, now, taskInfoReqList);
        }

        if (!taskInfoReqList.isEmpty()) {
            iTaskInfoService.updateGovTaskInfo(taskInfoReqList);
        }
    }

    /**
     * 处理批次超时任务
     */
    private void processBatchTimeoutTasks(List<String> taskIdBatch, LocalDateTime now,
                                          List<TaskInfoReq> taskInfoReqList) {
        List<Long> taskIds = taskIdBatch.stream()
                .map(Long::valueOf)
                .collect(Collectors.toList());

        List<TaskInfo> taskInfos = taskInfoMapper.selectBatchIds(taskIds);
        List<String> processedTaskIds = new ArrayList<>();

        for (TaskInfo taskInfo : taskInfos) {
            try {
                if (!TaskStatusEnum.END.getStatus().equals(taskInfo.getStatus())) {
                    processSingleTimeoutTask(taskInfo, now, taskInfoReqList);
                }
                processedTaskIds.add(taskInfo.getId().toString());
            } catch (Exception e) {
                log.error("处理超时任务失败, taskId: {}", taskInfo.getId(), e);
            }
        }

        if (!processedTaskIds.isEmpty()) {
            taskTimeoutRedisService.batchRemoveTasksFromTimeoutQueue(processedTaskIds);
        }
    }

    /**
     * 处理单个超时任务
     */
    private void processSingleTimeoutTask(TaskInfo taskInfo, LocalDateTime now,
                                          List<TaskInfoReq> taskInfoReqList) {
        if (Objects.equals(TaskStatusEnum.PAUSE.getStatus(), taskInfo.getStatus())) {
            taskInfo.setTaskOverReason(TASK_OVER_REASON[0]);
        } else {
            taskInfo.setTaskOverReason(TASK_OVER_REASON[1]);
        }

        taskInfo.setStatus(TaskStatusEnum.END.getStatus());
        taskInfo.setUpdateTime(now);
        taskInfoMapper.updateById(taskInfo);

        TaskInfoReq taskInfoReq = new TaskInfoReq();
        BeanUtils.copyProperties(taskInfo, taskInfoReq);
        taskInfoReqList.add(taskInfoReq);
    }

    private <T> List<List<T>> partitionList(List<T> list, int batchSize) {
        List<List<T>> batches = new ArrayList<>();
        for (int i = 0; i < list.size(); i += batchSize) {
            batches.add(list.subList(i, Math.min(i + batchSize, list.size())));
        }
        return batches;
    }

    /**
     * 初始化现有任务到Redis
     */
    @PostConstruct
    public void initExistingTasksToRedis() {
        log.info("开始初始化现有任务到Redis队列");
        try {
            // 1. 初始化超时任务（进行中 或 待进行 的都可能有结束时间）
            List<TaskInfo> existingTasks = taskInfoMapper.selectList(
                    Wrappers.lambdaQuery(TaskInfo.class)
                            .eq(TaskInfo::getIsDel, YesOrNoStatus.NO.getCode())
                            .ne(TaskInfo::getStatus, TaskStatusEnum.END.getStatus())
                            .eq(TaskInfo::getTaskProcessStatus, ProcessStatus.SQTG.getCode())
                            .isNotNull(TaskInfo::getTaskEndTime)
            );

            // 2. 初始化待开始任务（只有待进行的才需要）
            List<TaskInfo> pendingStartTasks = taskInfoMapper.selectList(
                    Wrappers.lambdaQuery(TaskInfo.class)
                            .eq(TaskInfo::getIsDel, YesOrNoStatus.NO.getCode())
                            .eq(TaskInfo::getStatus, TaskStatusEnum.NOT_PERFORMED.getStatus())
                            .eq(TaskInfo::getTaskProcessStatus, ProcessStatus.SQTG.getCode())
                            .isNotNull(TaskInfo::getTaskStartTime)
            );

            // 加入结束队列
            for (TaskInfo task : existingTasks) {
                try {
                    taskTimeoutRedisService.addTaskToTimeoutQueue(task);
                } catch (Exception e) {
                }
            }

            // 加入开始队列
            for (TaskInfo task : pendingStartTasks) {
                try {
                    taskTimeoutRedisService.addTaskToStartQueue(task);
                } catch (Exception e) {
                }
            }

        } catch (Exception e) {
            log.error("初始化现有任务到Redis失败", e);
        }
    }
}