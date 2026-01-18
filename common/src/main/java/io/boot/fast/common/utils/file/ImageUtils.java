package io.boot.fast.common.utils.file;

import io.boot.fast.common.config.ProjectConfig;
import io.boot.fast.common.constant.Constants;
import io.boot.fast.common.utils.StringUtils;
import net.coobird.thumbnailator.Thumbnails;
import org.apache.poi.util.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.math.BigDecimal;
import java.net.URL;
import java.net.URLConnection;
import java.util.Arrays;

/**
 * 图片处理工具类
 *
 * @author admin
 */
public class ImageUtils {
    private static final Logger log = LoggerFactory.getLogger(ImageUtils.class);

    public static byte[] getImage(String imagePath) {
        InputStream is = getFile(imagePath);
        try {
            return IOUtils.toByteArray(is);
        } catch (Exception e) {
            log.error("图片加载异常 {}", imagePath, e);
            return null;
        } finally {
            IOUtils.closeQuietly(is);
        }
    }

    public static InputStream getFile(String imagePath) {
        try {
            byte[] result = readFile(imagePath);
            if (result == null) {
                return null;
            }
            result = Arrays.copyOf(result, result.length);
            return new ByteArrayInputStream(result);
        } catch (Exception e) {
            log.error("获取图片异常 {}", imagePath, e);
        }
        return null;
    }

    /**
     * 读取文件为字节数据
     *
     * @param url 地址
     * @return 字节数据
     */
    public static byte[] readFile(String url) {
        InputStream in = null;
        ByteArrayOutputStream baos = null;
        try {
            if (url.startsWith("http")) {
                // 网络地址
                URL urlObj = new URL(url);
                URLConnection urlConnection = urlObj.openConnection();
                urlConnection.setConnectTimeout(30 * 1000);
                urlConnection.setReadTimeout(60 * 1000);
                urlConnection.setDoInput(true);
                in = urlConnection.getInputStream();
            } else {
                // 本机地址
                String localPath = ProjectConfig.getProfile();
                String downloadPath = localPath + StringUtils.substringAfter(url, Constants.RESOURCE_PREFIX);
                in = new FileInputStream(downloadPath);
            }
            return IOUtils.toByteArray(in);
        } catch (Exception e) {
            log.error("获取文件路径异常 {}", url, e);
            return null;
        } finally {
            IOUtils.closeQuietly(in);
            IOUtils.closeQuietly(baos);
        }
    }

    /**
     * 压缩图片到指定大小
     *
     * @param source   原始文件
     * @param desKb    目标大小（KB）
     * @param accuracy 每次缩小倍率，必须小于1
     * @return 压缩后的图片
     * @throws IOException e
     */
    public static byte[] compressPicCycle(byte[] source, long desKb, double accuracy) throws IOException {
        if (accuracy < 0 || accuracy >= 1) {
            throw new IllegalArgumentException("accuracy must less than 1");
        }
        long srcFileSize = source.length;
        //判断大小，如果小于，不压缩；如果大于等于，压缩
        if (srcFileSize <= desKb * 1024) {
            return source;
        }
        // 计算宽高
        BufferedImage bim = ImageIO.read(new ByteArrayInputStream(source));
        int srcWidth = bim.getWidth();
        int srcHeight = bim.getHeight();
        int desWidth = BigDecimal.valueOf(srcWidth).multiply(
                BigDecimal.valueOf(accuracy)).intValue();
        int desHeight = BigDecimal.valueOf(srcHeight).multiply(
                BigDecimal.valueOf(accuracy)).intValue();

        ByteArrayOutputStream baos = new ByteArrayOutputStream(); //字节输出流（写入到内存）
        Thumbnails.of(new ByteArrayInputStream(source)).size(desWidth, desHeight).outputQuality(accuracy).toOutputStream(baos);
        byte[] bytes1 = baos.toByteArray();
        baos.close();
        return compressPicCycle(bytes1, desKb, accuracy);
    }

    public static void main(String[] args) throws Exception {
        File src = new File("C:\\Users\\qq\\Pictures\\购车发票2.jpg");
        File file = new File("C:\\Users\\qq\\Pictures\\compressed.png");
        try (FileInputStream sFis = new FileInputStream(src); FileOutputStream tFos = new FileOutputStream(file)) {
            byte[] bytes = IOUtils.toByteArray(sFis);
            tFos.write(compressPicCycle(bytes, 500, 0.9));
        }
    }
}
