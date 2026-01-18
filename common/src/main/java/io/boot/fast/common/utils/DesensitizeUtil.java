package io.boot.fast.common.utils;

import org.apache.commons.lang3.StringUtils;

/**
 * @author qq
 * @date 2020/2/22
 */
public class DesensitizeUtil {

    /**
     * 脱敏姓名
     *
     * @param name
     * @return
     */
    public static String desensitizeName(String name) {
        if (StringUtils.isEmpty(name)) {
            return "";
        }
        int length = name.length();
        if (length < 2) {
            return "**";
        }
        if (length == 2) {
            return "*" + name.charAt(1);
        }
        return name.charAt(0) + StringUtils.repeat("*", Math.min(length - 2, 6)) + name.substring(length - 1);
    }

    /**
     * 脱敏身份证
     *
     * @param cardNo
     * @return
     */
    public static String desensitizeCardNo(String cardNo) {
        if (cardNo == null) {
            return "";
        }
        int length = cardNo.length();
        if (length > 8) {
            String s = StringUtils.repeat("*", Math.max(7, length - 8));
            return cardNo.replaceAll("(\\w{4})\\w*(\\w{4})", "$1" + s + "$2");
        }
        if (length < 2) {
            return "****";
        }
        return cardNo.replaceAll("(\\w{1})\\w*(\\w{1})", "$1******$2");
    }

    /**
     * 脱敏手机号
     *
     * @param mobile
     * @return
     */
    public static String desensitizeMobile(String mobile) {
        if (mobile == null) {
            return "";
        }
        int length = mobile.length();
        if (length > 7) {
            String s = StringUtils.repeat("*", Math.max(4, length - 8));
            return mobile.replaceAll("(\\d{3})\\d*(\\d{4})", "$1" + s + "$2");
        }
        if (length < 2) {
            return "****";
        }
        return mobile.replaceAll("(\\d{1})\\d*(\\d{1})", "$1******$2");
    }

    public static void main(String[] args) {
        System.out.println(desensitizeName("大江大河"));
        System.out.println(desensitizeCardNo("00111111111000"));
        System.out.println(desensitizeMobile("12211431"));
    }
}
