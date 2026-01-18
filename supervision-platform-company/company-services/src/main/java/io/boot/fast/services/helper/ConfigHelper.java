package io.boot.fast.services.helper;

import io.boot.fast.cache.redis.RedisService;
import io.boot.fast.common.constant.Constants;
import io.boot.fast.common.utils.spring.SpringUtils;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.function.Function;

/**
 * 配置工具类
 *
 * @author admin
 */
public class ConfigHelper {

    public static final Function<String, Integer> INTEGER_TRANSFER = Integer::parseInt;

    private static RedisService getRedisService() {
        return SpringUtils.getBean(RedisService.class);
    }

    /**
     * 查询指定配置缓存
     *
     * @param configKey    配置key
     * @param transfer     配置值转换
     * @param defaultValue 默认值
     * @return 指定格式配置value
     */
    public static <T> T parseConfigCache(String configKey, Function<String, T> transfer, T defaultValue) {
        try {
            String configCache = getConfigCache(configKey);
            if (StringUtils.hasText(configCache)) {
                return transfer.apply(configCache);
            } else {
                return defaultValue;
            }
        } catch (Exception ignore) {
        }
        return defaultValue;
    }

    /**
     * 查询指定配置缓存
     *
     * @param key 配置key
     * @return 配置value
     */
    public static String getConfigCache(String key) {
        return getRedisService().getCacheString(getCacheKey(key));
    }

    /**
     * 删除指定配置缓存
     *
     * @param key 配置键
     */
    public static void removeConfigCache(String key) {
        getRedisService().deleteObject(getCacheKey(key));
    }

    /**
     * 清空配置缓存
     */
    public static void clearConfigCache() {
        Collection<String> keys = getRedisService().keys(Constants.SYS_CONFIG_KEY + "*");
        getRedisService().deleteObject(keys);
    }

    /**
     * 设置cache key
     *
     * @param configKey 参数键
     * @return 缓存键key
     */
    private static String getCacheKey(String configKey) {
        return Constants.SYS_CONFIG_KEY + configKey;
    }

}
