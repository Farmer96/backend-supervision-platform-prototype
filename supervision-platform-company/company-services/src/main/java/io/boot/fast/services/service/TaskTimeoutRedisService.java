package io.boot.fast.services.service;

import io.boot.fast.dao.domain.entity.TaskInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class TaskTimeoutRedisService {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    // 结束/超时队列 (ZSet)
    private static final String TASK_TIMEOUT_QUEUE = "task:timeout:queue";
    // 开始队列 (ZSet) - 新增
    private static final String TASK_START_QUEUE = "task:start:queue";
    // 任务详情缓存 (Hash)
    private static final String TASK_INFO_HASH = "task:info:hash";

    /**
     * 添加任务到开始队列 (用于自动将状态从"待进行"改为"进行中")
     */
    public void addTaskToStartQueue(TaskInfo taskInfo) {
        if (Objects.isNull(taskInfo.getTaskStartTime())) {
            return;
        }

        Long taskId = taskInfo.getId();
        // 如果开始时间已经过了(且误差很大)，业务层可能直接处理了，但为了保险起见，只要没开始都可以加进去，
        // 由Scheduler去判断是否已经变更过状态
        long startTimestamp = taskInfo.getTaskStartTime()
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli();

        // 添加到开始队列有序集合
        redisTemplate.opsForZSet().add(TASK_START_QUEUE, taskId.toString(), startTimestamp);

        // 缓存任务信息 (公共方法)
        cacheTaskInfoToRedis(taskInfo);

        log.info("任务ID: {} 已添加到[开始队列]，预计开始时间: {}", taskId, taskInfo.getTaskStartTime());
    }

    /**
     * 添加任务到超时/结束队列 (用于自动将状态改为"已结束")
     */
    public void addTaskToTimeoutQueue(TaskInfo taskInfo) {
        if (Objects.isNull(taskInfo.getTaskEndTime())) {
            return;
        }

        Long taskId = taskInfo.getId();
        long timeoutTimestamp = taskInfo.getTaskEndTime()
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli();

        // 添加到结束队列有序集合
        redisTemplate.opsForZSet().add(TASK_TIMEOUT_QUEUE, taskId.toString(), timeoutTimestamp);

        // 缓存任务信息 (公共方法)
        cacheTaskInfoToRedis(taskInfo);

        log.info("任务ID: {} 已添加到[结束队列]，预计结束时间: {}", taskId, taskInfo.getTaskEndTime());
    }

    /**
     * 公共方法：存储任务基本信息到Hash
     * 用于后续Scheduler取出来处理时使用，避免频繁查库
     */
    private void cacheTaskInfoToRedis(TaskInfo taskInfo) {
        String taskIdStr = taskInfo.getId().toString();
        // 如果Hash中已经有该key，putAll会覆盖更新，这符合预期（比如任务信息被修改了）
        Map<String, Object> taskMap = new HashMap<>();
        taskMap.put("id", taskInfo.getId());
        taskMap.put("taskCode", taskInfo.getTaskCode());

        redisTemplate.opsForHash().putAll(TASK_INFO_HASH + ":" + taskIdStr, taskMap);
    }

    /**
     * 获取已到达开始时间的任务ID列表
     */
    public Set<String> getPendingStartTaskIds() {
        long now = System.currentTimeMillis();
        // 获取 score <= 当前时间 的任务
        Set<Object> startObjects = redisTemplate.opsForZSet().rangeByScore(TASK_START_QUEUE, 0, now);

        if (startObjects == null) {
            return new HashSet<>();
        }

        return startObjects.stream()
                .map(Object::toString)
                .collect(Collectors.toSet());
    }

    /**
     * 获取已到达结束时间的任务ID列表 (超时任务)
     */
    public Set<String> getTimeoutTaskIds() {
        long now = System.currentTimeMillis();
        Set<Object> timeoutObjects = redisTemplate.opsForZSet().rangeByScore(TASK_TIMEOUT_QUEUE, 0, now);

        if (timeoutObjects == null) {
            return new HashSet<>();
        }

        return timeoutObjects.stream()
                .map(Object::toString)
                .collect(Collectors.toSet());
    }

    /**
     * 获取任务信息
     */
    public Map<Object, Object> getTaskInfo(String taskId) {
        return redisTemplate.opsForHash().entries(TASK_INFO_HASH + ":" + taskId);
    }

    /**
     * 批量移除任务从[开始队列]
     * 注意：这里只移除ZSet中的引用，不删除Hash信息！
     * 因为任务开始后，还需要在[结束队列]中继续使用Hash信息，直到任务结束。
     */
    public void batchRemoveTasksFromStartQueue(Collection<String> taskIds) {
        if (taskIds == null || taskIds.isEmpty()) {
            return;
        }
        Object[] taskIdArray = taskIds.toArray();
        redisTemplate.opsForZSet().remove(TASK_START_QUEUE, taskIdArray);
        log.info("批量移除 {} 个任务从[开始队列]", taskIds.size());
    }

    /**
     * 批量移除任务从[结束队列]
     * 注意：这是任务生命周期的终点，所以会同时删除Hash信息。
     */
    public void batchRemoveTasksFromTimeoutQueue(Collection<String> taskIds) {
        if (taskIds == null || taskIds.isEmpty()) {
            return;
        }

        Object[] taskIdArray = taskIds.toArray();
        redisTemplate.opsForZSet().remove(TASK_TIMEOUT_QUEUE, taskIdArray);

        // 批量删除Hash信息 (清理缓存)
        for (String taskId : taskIds) {
            // 在删除前，先检查一下是否还在开始队列里（理论上不可能，但为了防止逻辑漏洞）
            // 如果任务只存在于结束队列，则安全删除Hash
            redisTemplate.delete(TASK_INFO_HASH + ":" + taskId);
        }

        log.info("批量移除 {} 个任务从[结束队列]并清理Hash缓存", taskIds.size());
    }

    /**
     * 检查任务是否存在于Hash中 (保留原方法)
     */
    public boolean isTaskExistsInRedis(String taskIdStr) {
        try {
            return redisTemplate.hasKey(TASK_INFO_HASH + ":" + taskIdStr);
        } catch (Exception e) {
            log.error("检查任务是否存在Redis时出错, taskId: {}", taskIdStr, e);
            return false;
        }
    }

    /**
     * 移除单个任务从[开始队列]
     */
    public void removeTaskFromStartQueue(String taskId) {
        if (taskId == null) {
            return;
        }
        redisTemplate.opsForZSet().remove(TASK_START_QUEUE, taskId);
    }
}