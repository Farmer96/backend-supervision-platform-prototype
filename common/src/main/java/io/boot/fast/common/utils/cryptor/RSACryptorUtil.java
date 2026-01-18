package io.boot.fast.common.utils.cryptor;

import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.sign.Base64;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/**
 * @author qq on 2022/1/24
 */
@SuppressWarnings("all")
public class RSACryptorUtil {

    public static final String KEY_ALGORITHM = "RSA";
    public static final String KEY_ALGORITHM1 = "RSA/None/OAEPWITHSHA-256ANDMGF1PADDING";

    public static String publicEncrypt(String plaintext, String base64key) {
        try {
            return encrypt(plaintext, getPublicKey(base64key));
        } catch (Exception e) {
            throw new BusinessException("公钥加密失败", e);
        }
    }

    public static String publicDecrypt(String ciphertext, String base64key) {
        try {
            return decrypt(ciphertext, getPublicKey(base64key));
        } catch (Exception e) {
            throw new BusinessException("公钥解密失败", e);
        }
    }

    public static String privateEncrypt(String plaintext, String base64key) {
        try {
            return encrypt(plaintext, getPrivateKey(base64key));
        } catch (Exception e) {
            throw new BusinessException("私钥加密失败", e);
        }
    }

    public static String privateDecrypt(String ciphertext, String base64key) {
        try {
            return decrypt(ciphertext, getPrivateKey(base64key));
        } catch (Exception e) {
            throw new BusinessException("私钥解密失败", e);
        }
    }

    private static String encrypt(String plaintext, Key key) {
        try {
            Cipher cipher = Cipher.getInstance(KEY_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] bytes = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            return Base64.encode(bytes);
        } catch (Exception e) {
            throw new BusinessException("加密失败", e);
        }
    }

    public static String decrypt(String ciphertext, Key key) {
        try {
            Cipher cipher = Cipher.getInstance(KEY_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, key);
            byte[] bytes = cipher.doFinal(Base64.decode(ciphertext));
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new BusinessException("解密失败", e);
        }
    }

    private static PublicKey getPublicKey(String base64key) {
        try {
            return getKeyFactory().generatePublic(getPublicKeySpec(base64key));
        } catch (InvalidKeySpecException e) {
            throw new BusinessException("获取公钥失败", e);
        }
    }

    private static PrivateKey getPrivateKey(String base64key) {
        try {
            return getKeyFactory().generatePrivate(getPrivateKeySpec(base64key));
        } catch (InvalidKeySpecException e) {
            throw new BusinessException("获取私钥钥失败", e);
        }
    }

    private static KeySpec getPublicKeySpec(String base64key) {
        return new X509EncodedKeySpec(Base64.decode(base64key));
    }

    private static KeySpec getPrivateKeySpec(String base64key) {
        return new PKCS8EncodedKeySpec(Base64.decode(base64key));
    }

    private static KeyFactory getKeyFactory() {
        try {
            return KeyFactory.getInstance(KEY_ALGORITHM);
        } catch (NoSuchAlgorithmException e) {
            throw new BusinessException("KeyFactory初始化异常", e);
        }
    }

    private static void consoleOneKeyPair() {
        try {
            KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance(KEY_ALGORITHM);
            // 初始化密钥对生成器，密钥大小为96-1024位
            keyPairGen.initialize(2048, new SecureRandom());
            // 生成一个密钥对，保存在keyPair中
            KeyPair keyPair = keyPairGen.generateKeyPair();
            // 得到私钥
            RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
            // 得到公钥
            RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();

            String key1 = Base64.encode(publicKey.getEncoded());
            String key2 = Base64.encode(privateKey.getEncoded());

            System.out.println("公钥：" + key1);
            System.out.println("私钥：" + key2);

        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
////        consoleOneKeyPair();
//        String publicKey = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDRf0ebHPds3zoggP7fUjZ9Bo/fFgcgHegHzA4v5yj/UN2jwbri7iGe8Hp9gLCkFVz8nNXftkgyQCUVtO5aCFr5HT58XYicbcy5pCbobar6zgKisqmYIeEV3/l6MXhe3Hj6s7OUNxS1GDns9bl/GROgRQ9vzMvgt2hiuVDNudUnGwIDAQAB";
//        String privateKey = "MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBANF/R5sc92zfOiCA/t9SNn0Gj98WByAd6AfMDi/nKP9Q3aPBuuLuIZ7wen2AsKQVXPyc1d+2SDJAJRW07loIWvkdPnxdiJxtzLmkJuhtqvrOAqKyqZgh4RXf+XoxeF7cePqzs5Q3FLUYOez1uX8ZE6BFD2/My+C3aGK5UM251ScbAgMBAAECgYBOm7Kzqj/RE0XNUnnQNBoL+b1cWPidfXtGCbQ9F0DT5HT18Eh+xBnLeLKNiw880mNMylCaG9ylNlpz9asGD2KKrqsSKLkCVdM39QsetP08umdUvtZWISdT93oqDqD5BABKQo7FWLEYfapIA5Lg2mTGPGeXaLaILriNyqpfsjSGyQJBAPrqhbCUIFi1azz7EfdBOrq8/bptVqLib58yhu8pCLOlg65bChVq7FRlDiYEGpclpDkOxWbxSmdQ9/75taX9AD8CQQDVvevp2oVRbGcFSuzv8ZObLZWqLZE2kL8avzW1z+BbTW3vK+wGd4V2/Cbc1kuPxNDM8vpd4VLfSb7UnTbS1GIlAkEAoXrG+SILQyvWTRODt216X217mTv+sqspjPnWjxoIaJ0Phuk+LxR17cZveZXQiw+Fhdb0wdBtwtoAEE8iUSXmvwJAFh5nUXX5oelz58pPJq17Nu3KtSeuBVWJUT1EU6JFd21V2RBUhn7L4vpJE0Vh4GjfqrXiTuDIcK7y/pGeYMb1uQJAc3WweSwKs5p4QVi7wpEeYDE4CEnEN4vNIykQhgNPQaIBRvneayvC+e3Ia054heHyILcSUNpyIG5MYv8a5Tt/uA==";
//
//        String plaintext = "我是明文";
//        long s1 = System.currentTimeMillis();
//        System.out.println("明文：" + plaintext);
//        String ciphertext1 = publicEncrypt(plaintext, publicKey);
//        long s2 = System.currentTimeMillis();
//        System.out.println("公钥加密：" + ciphertext1 + "->耗时：" + (s2 - s1));
//        String plaintext1 = privateDecrypt(ciphertext1, privateKey);
//        long s3 = System.currentTimeMillis();
//        System.out.println("私钥解密：" + plaintext1 + "->耗时：" + (s3 - s2));
//
//        String ciphertext2 = privateEncrypt(plaintext, privateKey);
//        long s4 = System.currentTimeMillis();
//        System.out.println("私钥加密：" + ciphertext2 + "->耗时：" + (s4 - s3));
//        String plaintext2 = publicDecrypt(ciphertext2, publicKey);
//        long s5 = System.currentTimeMillis();
//        System.out.println("共钥解密：" + plaintext2 + "->耗时：" + (s5 - s4));
    }
}
