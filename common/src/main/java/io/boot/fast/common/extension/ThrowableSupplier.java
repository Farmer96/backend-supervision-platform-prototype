package io.boot.fast.common.extension;

/**
 * @author qq on 2021/12/29
 */
@FunctionalInterface
public interface ThrowableSupplier<T> {

    /**
     * get
     *
     * @return get
     * @throws Throwable e
     */
    T get() throws Throwable;
}
