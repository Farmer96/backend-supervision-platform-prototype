package io.boot.fast.common.utils.qrcode;

import io.boot.fast.common.utils.qrcode.imp.SimpleLogoDrawingImpl;
import io.boot.fast.common.utils.qrcode.imp.SimpleTextDrawingImpl;
import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.apache.commons.lang3.StringUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Hashtable;

/**
 * 二维码工具类
 *
 * @author qq on 2021/12/15
 */
public final class Qrcode {

    //二维码宽度
    public static final int WIDTH = 430;

    //二维码高度
    public static final int HEIGHT = 430;

    //内容编码
    public static final String CHARACTER_SET = "utf-8";

    //纠错级别
    public static final ErrorCorrectionLevel ERROR_LEVEL = ErrorCorrectionLevel.M;

    //边缘空白
    public static final int MARGIN = 2;

    //生成二维码
    public static Builder encode(String content) {
        return encode(content, HEIGHT, WIDTH, Color.BLACK.getRGB(), Color.WHITE.getRGB());
    }

    //生成二维码
    public static Builder encode(String content, int frontColor) {
        return encode(content, HEIGHT, WIDTH, frontColor, Color.WHITE.getRGB());
    }

    //生成二维码
    public static Builder encode(String content, int height, int width, int frontColor, int backgroundColor) {
        try {
            Hashtable<EncodeHintType, Object> hints = new Hashtable<EncodeHintType, Object>();
            /*设置纠错级别(L 7%~M 15%~Q 25%~H 30%),纠错级别越高存储的信息越少*/
            hints.put(EncodeHintType.ERROR_CORRECTION, ERROR_LEVEL);
            /*设置编码格式*/
            hints.put(EncodeHintType.CHARACTER_SET, CHARACTER_SET);
            /*设置边缘空白*/
            hints.put(EncodeHintType.MARGIN, MARGIN);

            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                    content, BarcodeFormat.QR_CODE, width, height, hints);

            BufferedImage qrcodeImage = new BufferedImage(bitMatrix.getWidth(), bitMatrix.getHeight(), BufferedImage.TYPE_INT_RGB);
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    qrcodeImage.setRGB(x, y, bitMatrix.get(x, y) ? frontColor : backgroundColor);
                }
            }
            return new Builder(qrcodeImage);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    //读取二维码
    public static String decode(InputStream input) {

        try {
            BufferedImage image = ImageIO.read(input);
            /*判断是否是图片*/
            if (image == null) {
                throw new RuntimeException("Input Stream is null");
            }
            /*解析二维码用到的辅助类*/
            LuminanceSource source = new BufferedImageLuminanceSource(image);
            HybridBinarizer binarizer = new HybridBinarizer(source);
            BinaryBitmap bitmap = new BinaryBitmap(binarizer);
            Hashtable<DecodeHintType, Object> hints = new Hashtable<>();
            /*解码设置编码方式为：UTF-8*/
            hints.put(DecodeHintType.CHARACTER_SET, CHARACTER_SET);
            //高精度
            hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
            //复杂模式
//            hints.put(DecodeHintType.PURE_BARCODE, Boolean.TRUE);
            Result result = new MultiFormatReader().decode(bitmap, hints);
            return result.getText();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }

    }

    public static class Builder {

        private final BufferedImage qrcodeImage;

        private String text;

        private TextDrawing textDrawing;

        private InputStream logo;

        private LogoDrawing logoDrawing;

        public Builder(BufferedImage qrcodeImage) {
            this.qrcodeImage = qrcodeImage;
        }

        public Builder text(String text, TextDrawing textDrawing) {
            this.text = text;
            this.textDrawing = textDrawing;
            return this;
        }

        public Builder text(String text) {
            this.text(text, new SimpleTextDrawingImpl());
            return this;
        }


        public Builder logo(InputStream logo, LogoDrawing logoDrawing) {
            this.logo = logo;
            this.logoDrawing = logoDrawing;
            return this;
        }

        public Builder logo(InputStream logo) {
            this.logo(logo, new SimpleLogoDrawingImpl());
            return this;
        }

        public BufferedImage build() {
            //采用的图层覆盖，所以要文字显示在logo上，必须先生成logo 再生成文字
            //生成logo
            if (logo != null) {
                try {
                    logoDrawing.drawing(ImageIO.read(logo), qrcodeImage);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

            //生成文字
            if (StringUtils.isNotBlank(text)) {
                textDrawing.drawing(text, qrcodeImage);
            }
            return qrcodeImage;
        }
    }

}
