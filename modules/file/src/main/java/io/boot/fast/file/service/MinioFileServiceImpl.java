package io.boot.fast.file.service;

import io.boot.fast.common.utils.LogUtils;
import io.boot.fast.file.config.MinioProperties;
import io.boot.fast.file.utils.FileUploadUtils;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.Base64Utils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.ByteArrayInputStream;

/**
 * Minio 文件存储
 *
 * @author admin
 */
@Service("minioImpl")
@ConditionalOnBean(value = {MinioProperties.class, MinioClient.class,})
public class MinioFileServiceImpl implements IFileService {
    @Autowired
    private MinioProperties minioProperties;

    @Autowired
    private MinioClient client;

    @PostConstruct
    public void init() {
        LogUtils.info("初始化Minio文件服务");
    }

    /**
     * 本地文件上传接口
     *
     * @param file 上传的文件
     * @return 访问地址
     * @throws Exception
     */
    @Override
    public String uploadFile(MultipartFile file) throws Exception {
        String fileName = FileUploadUtils.extractFilename(file);
        PutObjectArgs args = PutObjectArgs.builder().bucket(minioProperties.getBucketName()).object(fileName).stream(file.getInputStream(), file.getSize(), -1).contentType(file.getContentType()).build();
        client.putObject(args);
        return minioProperties.getUrl() + "/" + minioProperties.getBucketName() + "/" + fileName;
    }

    @Override
    public String uploadFilePlus(MultipartFile file) throws Exception {
        String fileName = FileUploadUtils.extractFilename(file);
        PutObjectArgs args = PutObjectArgs.builder().bucket(minioProperties.getBucketName()).object(fileName).stream(file.getInputStream(), file.getSize(), -1).contentType(file.getContentType()).build();
        client.putObject(args);
        return minioProperties.getUrl() + "/" + minioProperties.getBucketName() + "/" + fileName;
    }

    @Override
    public String uploadImage(String base64, String fileName, String fileExt) throws Exception {
        ByteArrayInputStream is = new ByteArrayInputStream(Base64Utils.decodeFromString(base64));
        PutObjectArgs args = PutObjectArgs.builder().bucket(minioProperties.getBucketName()).object(fileName).stream(is, is.available(), -1).contentType(MediaType.IMAGE_JPEG_VALUE).build();
        client.putObject(args);
        return minioProperties.getUrl() + "/" + minioProperties.getBucketName() + "/" + fileName;
    }

    @Override
    public boolean isUploadedFile(String url) {
        return url != null && url.startsWith(minioProperties.getUrl());
    }
}
