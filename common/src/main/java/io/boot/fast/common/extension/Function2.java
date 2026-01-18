package io.boot.fast.common.extension;

/**
 * @author qq on 2022/2/11
 */
@FunctionalInterface
public interface Function2<T1, T2, TResult> {

    /**
     * apply
     *
     * @param item1 item1
     * @param item2 item2
     * @return result
     */
    TResult apply(T1 item1, T2 item2);
}
