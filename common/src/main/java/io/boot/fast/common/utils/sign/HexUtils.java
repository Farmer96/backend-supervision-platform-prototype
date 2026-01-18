package io.boot.fast.common.utils.sign;

/**
 * @author qq on 2022/1/11
 */
public class HexUtils {

    /**
     * byte数组转16进制字符串
     *
     * @param bytes bytes
     * @return hex
     */
    public static String toHex(byte[] bytes) {
        if (bytes == null) {
            return "";
        }
        StringBuilder buf = new StringBuilder(bytes.length * 2);
        int i;

        for (i = 0; i < bytes.length; i++) {
            if ((bytes[i] & 0xff) < 0x10) {
                buf.append("0");
            }
            buf.append(Long.toString(bytes[i] & 0xff, 16));
        }
        return buf.toString();
    }
}
