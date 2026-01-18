package io.boot.fast.common.utils.file;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class FileMd5 {

    public static String GetFileMd5(String filePath)
    {
        String strMd5 = new String();
        do
        {
            if(filePath.isEmpty()) break;
            try 
            {
                // 获取MD5 MessageDigest 实例
                MessageDigest digest = MessageDigest.getInstance("MD5");
                // 使用DigestInputStream来读取文件，并自动计算MD5摘要
                try (InputStream fis = new FileInputStream(filePath);
                    DigestInputStream dis = new DigestInputStream(fis, digest))
                    {
                    byte[] buffer = new byte[1024]; // 创建一个缓冲区
                    int bytesRead = 0;
                    // 读取文件内容，这会触发digest的更新
                    while ((bytesRead = dis.read(buffer)) != -1) {
                        // 注意：此处不需要做任何事情，因为DigestInputStream会在读取时自动更新digest
                    }
                    // 获取最终的MD5摘要
                    byte[] md5Bytes = digest.digest();
                    // 将字节数组转换为十六进制字符串
                    StringBuilder sb = new StringBuilder();
                    for (byte b : md5Bytes) {
                        sb.append(String.format("%02x", b));
                    }
                    // 输出MD5哈希值
                    strMd5 = sb.toString();
                } catch (IOException e) {
                    System.err.println("Error reading file: " + e.getMessage());
                }
            } catch (NoSuchAlgorithmException e) {
                System.err.println("MD5 algorithm is not available.");
            }
        }while(false);
        return strMd5;
    }
}
