package io.boot.fast.common.utils.uuid;

import java.util.concurrent.ThreadLocalRandom;

/**
 * ID生成器工具类
 *
 * @author admin
 */
public class IdUtils {
    /**
     * 获取随机UUID
     *
     * @return 随机UUID
     */
    public static String randomUUID() {
        return UUID.randomUUID().toString();
    }

    /**
     * 简化的UUID，去掉了横线
     *
     * @return 简化的UUID，去掉了横线
     */
    public static String simpleUUID() {
        return UUID.randomUUID().toString(true);
    }

    /**
     * 获取随机UUID，使用性能更好的ThreadLocalRandom生成UUID
     *
     * @return 随机UUID
     */
    public static String fastUUID() {
        return UUID.fastUUID().toString();
    }

    /**
     * 简化的UUID，去掉了横线，使用性能更好的ThreadLocalRandom生成UUID
     *
     * @return 简化的UUID，去掉了横线
     */
    public static String fastSimpleUUID() {
        return UUID.fastUUID().toString(true);
    }

    public static long generateIdFromUuid() {
        // 使用更强的哈希组合
        long timestamp = System.nanoTime();
        int random = ThreadLocalRandom.current().nextInt();
        long threadId = Thread.currentThread().getId();

        // 混合哈希
        long mixed = timestamp ^ ((long) random << 32) ^ threadId;

        // Jenkins one-at-a-time hash算法
        long hash = 0;
        byte[] bytes = String.valueOf(mixed).getBytes();
        for (byte b : bytes) {
            hash += b & 0xFF;
            hash += hash << 10;
            hash ^= hash >> 6;
        }
        hash += hash << 3;
        hash ^= hash >> 11;
        hash += hash << 15;

        // 映射到10位数范围

        return Math.abs(hash) % 9000000000L + 1000000000L;
    }
}
