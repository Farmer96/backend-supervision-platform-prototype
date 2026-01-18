package io.boot.fast.resttemplate.core;

import io.boot.fast.common.utils.file.FileUtils;
import org.apache.commons.io.IOUtils;
import org.springframework.core.io.AbstractResource;
import org.springframework.lang.NonNull;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

/**
 * 文件请求
 *
 * @author qq on 2021/12/17
 */
public class RestFile extends AbstractResource {
    private final String filename;
    private final byte[] byteArray;

    public RestFile(String filename, @NonNull byte[] byteArray) {
        this.filename = filename == null ? String.valueOf(byteArray.length) : filename;
        this.byteArray = byteArray;
    }

    public static RestFile create(MultipartFile file) throws IOException {
        return new RestFile(file.getOriginalFilename(), IOUtils.toByteArray(file.getInputStream()));
    }

    public static RestFile create(String url) throws IOException {
        return new RestFile(FileUtils.getName(url), IOUtils.toByteArray(new URL(url)));
    }

    @Override
    @NonNull
    public String getDescription() {
        return filename;
    }

    @Override
    @NonNull
    public InputStream getInputStream() throws IOException {
        return new ByteArrayInputStream(this.byteArray);
    }

    @Override
    public String getFilename() {
        return filename;
    }

    public byte[] getByteArray() {
        return byteArray;
    }

    @Override
    @NonNull
    public String toString() {
        return "RestFile->" + filename + "[" + byteArray.length + "byte]";
    }
}
