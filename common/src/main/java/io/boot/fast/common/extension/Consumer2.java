package io.boot.fast.common.extension;

/**
 * @author qq on 2022/2/11
 */
@FunctionalInterface
public interface Consumer2<T1, T2> {

    /**
     * accept
     *
     * @param item1 item1
     * @param item2 item2
     */
    void accept(T1 item1, T2 item2);
}
