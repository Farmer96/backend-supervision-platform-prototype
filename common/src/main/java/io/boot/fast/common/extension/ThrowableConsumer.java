package io.boot.fast.common.extension;

/**
 * @author qq on 2021/12/29
 */
@FunctionalInterface
public interface ThrowableConsumer<T> {

    /**
     * accept
     *
     * @param t t
     * @throws Throwable e
     */
    void accept(T t) throws Throwable;
}
