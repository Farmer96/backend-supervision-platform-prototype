package io.boot.fast.file.utils;

import org.springframework.util.StringUtils;

/**
 * @author qq on 2022/4/1
 */
public class FileValidUtil {

    public static void validateFileUrl(String url) {
        if (!StringUtils.hasText(url)) {
            return;
        }
        if (!FileServiceHolder.getDefault().isUploadedFile(url)) {
            throw new IllegalArgumentException("文件地址[" + url + "]不合法");
        }
    }
}
