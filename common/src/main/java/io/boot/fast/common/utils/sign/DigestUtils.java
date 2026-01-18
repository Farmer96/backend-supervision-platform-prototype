package io.boot.fast.common.utils.sign;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 摘要算法工具
 *
 * @author qq on 2022/1/11
 */
public class DigestUtils {

    /**
     * md5摘要
     *
     * @param plain message
     * @return md5
     */
    public static byte[] md5Digest(String plain) {
        MessageDigest digest = getDigest("MD5");
        return digest.digest(plain.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * md5摘要
     *
     * @param plain message
     * @return md5 hex
     */
    public static String md5DigestAsHex(String plain) {
        return new String(HexUtils.toHex(md5Digest(plain)).getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8);
    }

    /**
     * sha-256摘要
     *
     * @param plain message
     * @return sha256
     */
    public static byte[] sha256Digest(String plain) {
        MessageDigest digest = getDigest("SHA-256");
        return digest.digest(plain.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * sha-256摘要
     *
     * @param plain message
     * @return sha256 hex
     */
    public static String sha256DigestAsHex(String plain) {
        return new String(HexUtils.toHex(sha256Digest(plain)).getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8);
    }

    private static MessageDigest getDigest(String algorithm) {
        try {
            return MessageDigest.getInstance(algorithm);
        } catch (NoSuchAlgorithmException var2) {
            throw new IllegalStateException("Could not find MessageDigest with algorithm \"" + algorithm + "\"", var2);
        }
    }
}
