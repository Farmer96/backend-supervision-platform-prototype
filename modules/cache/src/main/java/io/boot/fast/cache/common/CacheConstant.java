package io.boot.fast.cache.common;

/**
 * @author qq on 2021/11/30
 */
public abstract class CacheConstant {
    /**
     * 缓存穿透值
     */
    public static final String PENETRATION_DATA_STRING = "$penetration_data$";
    //缓存时间，单位S:秒, M:分, H:小时, D:天
    /**
     * 1秒
     */
    public static final int CACHE_TIME_S_1 = 1;
    /**
     * 2秒
     */
    public static final int CACHE_TIME_S_2 = 2;
    /**
     * 5秒
     */
    public static final int CACHE_TIME_S_5 = 5;
    /**
     * 10秒
     */
    public static final int CACHE_TIME_S_10 = 10;
    /**
     * 20秒
     */
    public static final int CACHE_TIME_S_20 = 20;
    /**
     * 30秒
     */
    public static final int CACHE_TIME_S_30 = 30;
    /**
     * 1分钟
     */
    public static final int CACHE_TIME_M_1 = 60;
    /**
     * 2分钟
     */
    public static final int CACHE_TIME_M_2 = CACHE_TIME_M_1 * 2;
    /**
     * 5分钟
     */
    public static final int CACHE_TIME_M_5 = CACHE_TIME_M_1 * 5;
    /**
     * 10分钟
     */
    public static final int CACHE_TIME_M_10 = CACHE_TIME_M_1 * 10;
    /**
     * 20分钟
     */
    public static final int CACHE_TIME_M_20 = CACHE_TIME_M_1 * 20;
    /**
     * 30分钟
     */
    public static final int CACHE_TIME_M_30 = CACHE_TIME_M_1 * 30;
    /**
     * 1小时
     */
    public static final int CACHE_TIME_H_1 = CACHE_TIME_M_1 * 60;
    /**
     * 2小时
     */
    public static final int CACHE_TIME_H_2 = CACHE_TIME_H_1 * 2;
    /**
     * 12小时
     */
    public static final int CACHE_TIME_H_16 = CACHE_TIME_H_1 * 12;
    /**
     * 1天
     */
    public static final int CACHE_TIME_D_1 = CACHE_TIME_H_1 * 24;
    /**
     * 3天
     */
    public static final int CACHE_TIME_D_3 = CACHE_TIME_D_1 * 3;
    /**
     * 7天
     */
    public static final int CACHE_TIME_D_7 = CACHE_TIME_D_1 * 7;
    /**
     * 30天
     */
    public static final int CACHE_TIME_D_30 = CACHE_TIME_D_1 * 30;

    /**
     * 格式化获取redis key
     *
     * @param format e.g. xxxx:%s:%d
     * @param args   参数值
     * @return key
     */
    public static String getKey(String format, Object... args) {
        if (format != null && args != null && args.length > 0) {
            return String.format(format, args);
        }
        return format;
    }

    /**
     * 组合redis hkey
     *
     * @param keys hkey值
     * @return hkey
     */
    public static String concatHkey(String... keys) {
        return String.join(":", keys);
    }
}
