package io.boot.fast.common.utils.qrcode;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * @author qq on 2021/12/15
 */
@SuppressWarnings("all")
public abstract class QrUtils {
    //文件格式
    public static final String FORMAT = "png";

    public static String decode(InputStream is) {
        return Qrcode.decode(is);
    }

    public static BufferedImage encode(String content) {
        return Qrcode.encode(content).build();
    }

    public static void encode(String content, OutputStream output) {
        if (output == null) {
            throw new RuntimeException("Output Stream is null");
        }
        try {
            ImageIO.write(encode(content), FORMAT, output);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void main(String[] args) {
        String file = "C:\\Users\\qq\\Desktop\\华苏\\购车发票2.jpg";
//        String file = "C:\\Users\\qq\\Pictures\\qr1.png";
        try (FileInputStream fis = new FileInputStream(file)) {
            String decode = decode(fis);
            System.out.println(decode);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
