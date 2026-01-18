package io.boot.fast.common.utils.sign;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Md5加密方法
 *
 * @author admin
 */
public class Md5Utils {
    private static final Logger log = LoggerFactory.getLogger(Md5Utils.class);

    /**
     * 获取md5值
     *
     * @param s 消息
     * @return MD5
     */
    public static String md5(String s) {
        try {
            return DigestUtils.md5DigestAsHex(s);
        } catch (Exception e) {
            log.error("md5 error...", e);
            return s;
        }
    }

    public static void main(String[] args) {
    }
}
