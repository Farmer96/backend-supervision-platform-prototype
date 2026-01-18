package io.boot.fast.common.extension;

/**
 * @author qq on 2021/12/29
 */
@FunctionalInterface
public interface ThrowableRunnable {

    /**
     * accept
     *
     * @throws Throwable e
     */
    @SuppressWarnings("all")
    void run() throws Throwable;
}
