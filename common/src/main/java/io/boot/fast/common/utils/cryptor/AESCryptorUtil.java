package io.boot.fast.common.utils.cryptor;

import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.sign.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * @author qq on 2021/12/28
 */
@SuppressWarnings("all")
public class AESCryptorUtil {
    private static final String KEY_ALGORITHM = "AES";
    private static final String DEFAULT_CIPHER_ALGORITHM = "AES/ECB/PKCS5Padding";
    private static final String DEFAULT_CIPHER_ALGORITHM1 = "AES/GCM/NoPadding";

    //128/192/256三种，当前使用16*8=128位，密文字节长度=原文字节长度+(16-原文字节长度%16)
    private static final byte[] KEYS = "eR9QeUQWfK3mkIDA".getBytes();

    public static byte[] encrypt(byte[] content) {
        byte[] result = null;
        try {
            Cipher cipher = Cipher.getInstance(DEFAULT_CIPHER_ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(KEYS, KEY_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            result = cipher.doFinal(content);
        } catch (Exception ignore) {
        }
        return result;
    }

    public static byte[] decrypt(byte[] content) {
        try {
            Cipher cipher = Cipher.getInstance(DEFAULT_CIPHER_ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(KEYS, KEY_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            return cipher.doFinal(content);
        } catch (Exception ignore) {
        }
        return null;
    }

    public static String encrypt(String content) {
        return Base64.encode(encrypt(content.getBytes(StandardCharsets.UTF_8)));
    }

    public static String decrypt(String content) {
        byte[] bytes = decrypt(Base64.decode(content));
        if (bytes == null) {
            return StringUtils.EMPTY;
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public static void main(String[] args) {
        //do nothing
    }
}

