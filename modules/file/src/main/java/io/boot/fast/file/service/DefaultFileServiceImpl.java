package io.boot.fast.file.service;

import io.boot.fast.common.utils.LogUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;

/**
 * @author qq on 2021/12/2
 */
@Service
@ConditionalOnMissingBean(value = {LocalFileServiceImpl.class, MinioFileServiceImpl.class, FastDfsFileServiceImpl.class})
public class DefaultFileServiceImpl implements IFileService {
    @Override
    public String uploadFile(MultipartFile file) throws Exception {
        throw new Exception("文件服务未配置");
    }

    @Override
    public String uploadFilePlus(MultipartFile file) throws Exception {
        throw new Exception("文件服务未配置");
    }

    @Override
    public String uploadImage(String base64, String fileName, String fileExt) throws Exception {
        throw new Exception("文件服务未配置");
    }

    @Override
    public boolean isUploadedFile(String url) {
        return false;
    }

    @PostConstruct
    public void init() {
        LogUtils.error("文件服务未配置,初始化为缺省服务");
    }

}
