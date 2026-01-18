package io.boot.fast.common.utils;

import io.boot.fast.common.exception.BaseException;
import io.boot.fast.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.Callable;
import java.util.function.Function;

/**
 * 重试执行任务
 *
 * @author qq on 2023/11/20
 */
@Slf4j
public class RetryExecuteUtil {

    /**
     * 重试1次执行任务
     *
     * @param runnable 任务
     */
    public static void execute(Runnable runnable) {
        execute(runnable, 1);
    }

    /**
     * 重试执行任务
     *
     * @param runnable   任务
     * @param retryTimes 重试次数
     */
    public static void execute(Runnable runnable, int retryTimes) {
        execute(runnable, retryTimes, 0, e -> true);
    }

    /**
     * 重试执行任务
     *
     * @param runnable    任务
     * @param retryTimes  重试次数
     * @param isNeedRetry 是否需要重试
     */
    public static void execute(Runnable runnable, int retryTimes, Function<Exception, Boolean> isNeedRetry) {
        execute(runnable, retryTimes, 0, isNeedRetry);
    }

    /**
     * 重试1次执行任务
     *
     * @param callable 任务
     */
    public static <T> T execute(Callable<T> callable) {
        return execute(callable, 1);
    }

    /**
     * 重试执行任务
     *
     * @param callable   任务
     * @param retryTimes 重试次数
     */
    public static <T> T execute(Callable<T> callable, int retryTimes) {
        return execute(callable, retryTimes, 0, e -> true);
    }

    /**
     * 重试执行任务
     *
     * @param callable    任务
     * @param retryTimes  重试次数
     * @param isNeedRetry 是否需要重试
     */
    public static <T> T execute(Callable<T> callable, int retryTimes, Function<Exception, Boolean> isNeedRetry) {
        return execute(callable, retryTimes, 0, isNeedRetry);
    }

    /**
     * 重试执行任务
     *
     * @param runnable     任务
     * @param retryTimes   重试次数
     * @param retriedTimes 已重试次数
     * @param isNeedRetry  是否需要重试
     */
    private static void execute(Runnable runnable, int retryTimes, int retriedTimes, Function<Exception, Boolean> isNeedRetry) {
        try {
            runnable.run();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            if (Boolean.TRUE.equals(isNeedRetry.apply(e))) {
                if (retriedTimes < retryTimes) {
                    try {
                        Thread.sleep(50);
                    } catch (InterruptedException e1) {
                        Thread.currentThread().interrupt();
                    }
                    execute(runnable, retryTimes, ++retriedTimes, isNeedRetry);
                }
            }
            if (e instanceof BaseException) {
                throw (BaseException) e;
            } else {
                throw new BusinessException(e.getMessage(), e);
            }
        }
    }

    /**
     * 重试执行任务
     *
     * @param callable     任务
     * @param retryTimes   重试次数
     * @param retriedTimes 已重试次数
     * @param isNeedRetry  是否需要重试
     */
    private static <T> T execute(Callable<T> callable, int retryTimes, int retriedTimes, Function<Exception, Boolean> isNeedRetry) {
        try {
            return callable.call();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            if (Boolean.TRUE.equals(isNeedRetry.apply(e))) {
                if (retriedTimes < retryTimes) {
                    try {
                        Thread.sleep(50);
                    } catch (InterruptedException e1) {
                        Thread.currentThread().interrupt();
                    }
                    return execute(callable, retryTimes, ++retriedTimes, isNeedRetry);
                }
            }
            if (e instanceof BaseException) {
                throw (BaseException) e;
            } else {
                throw new BusinessException(e.getMessage(), e);
            }
        }
    }

    public static void main(String[] args) {
        //do nothing
    }

}
