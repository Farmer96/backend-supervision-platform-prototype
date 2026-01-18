package io.boot.fast.common.domain.entity;

/**
 * @author qq on 2022/3/18
 */
public interface CacheEntity {

    /**
     * 缓存key，null表示不用缓存， 强制为此格式 xxxxxx:%s
     *
     * @return key
     */
    String cacheFormat();
}
