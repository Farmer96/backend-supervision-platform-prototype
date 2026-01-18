package io.boot.fast.file.service;

import io.boot.fast.common.constant.Constants;
import io.boot.fast.common.utils.LogUtils;
import io.boot.fast.common.utils.file.FileUtils;
import io.boot.fast.file.config.LocalFileProperties;
import io.boot.fast.file.utils.FileUploadUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.util.Base64Utils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;

/**
 * 本地文件存储
 *
 * @author admin
 */
@Primary
@Service("localImpl")
@ConditionalOnBean(LocalFileProperties.class)
public class LocalFileServiceImpl implements IFileService {

    @Autowired
    private LocalFileProperties localFileProperties;

    @PostConstruct
    public void init() {
        LogUtils.info("初始化Local文件服务");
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
        String name = FileUploadUtils.upload(localFileProperties.getPath(), file);
        String url = localFileProperties.getDomain() + Constants.STATIC_PREFIX + localFileProperties.getPrefix() + name;
        return url;
    }

    /**
     * 本地文件上传接口
     *
     * @param file 上传的文件
     * @return 访问地址
     * @throws Exception
     */
    @Override
    public String uploadFilePlus(MultipartFile file) throws Exception {
        String name = FileUploadUtils.uploadPlus(localFileProperties.getPath(), file);
        String url = localFileProperties.getDomain() + Constants.STATIC_PREFIX + localFileProperties.getPrefix() + name;
        return url;
    }

    @Override
    public String uploadImage(String base64, String fileName, String fileExt) throws Exception {
        String path = FileUtils.writeBytes(Base64Utils.decodeFromString(base64), localFileProperties.getPath());
        String name = path.replace(localFileProperties.getPath(), "");
        name = name.replace(Constants.RESOURCE_PREFIX, "");
        if (name.charAt(0) == FileUtils.SLASH) {
            name = name.substring(1);
        }
        String url = localFileProperties.getDomain() + Constants.STATIC_PREFIX + localFileProperties.getPrefix() + name;
        return url;
    }

    @Override
    public boolean isUploadedFile(String url) {
        return url != null && url.startsWith(localFileProperties.getDomain());
    }
}
