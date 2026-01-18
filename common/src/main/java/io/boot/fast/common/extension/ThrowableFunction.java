package io.boot.fast.common.extension;

/**
 * @author qq on 2021/11/17
 */
@FunctionalInterface
public interface ThrowableFunction<T, R> {

    /**
     * apply
     *
     * @param t t
     * @return r
     * @throws Throwable e
     */
    R apply(T t) throws Throwable;
}
