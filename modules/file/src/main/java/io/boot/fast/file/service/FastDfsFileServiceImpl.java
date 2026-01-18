package io.boot.fast.file.service;

import io.boot.fast.common.utils.LogUtils;
import io.boot.fast.file.config.FdfsProperties;
import com.github.tobato.fastdfs.domain.fdfs.StorePath;
import com.github.tobato.fastdfs.service.FastFileStorageClient;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;
import org.springframework.util.Base64Utils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.PostConstruct;
import java.io.ByteArrayInputStream;

/**
 * FastDFS 文件存储
 *
 * @author admin
 */
@Service("fastDfsImpl")
@ConditionalOnBean(FdfsProperties.class)
public class FastDfsFileServiceImpl implements IFileService {

    @Autowired
    private FdfsProperties fdfsProperties;

    @Autowired
    private FastFileStorageClient storageClient;

    @PostConstruct
    public void init() {
        LogUtils.info("初始化FastDfs文件服务");
    }

    /**
     * FastDfs文件上传接口
     *
     * @param file 上传的文件
     * @return 访问地址
     * @throws Exception
     */
    @Override
    public String uploadFile(MultipartFile file) throws Exception {
        StorePath storePath = storageClient.uploadFile(file.getInputStream(), file.getSize(),
        FilenameUtils.getExtension(file.getOriginalFilename()), null);
        return fdfsProperties.getDomain() + "/" + storePath.getFullPath();
    }

    @Override
    public String uploadFilePlus(MultipartFile file) throws Exception
    {
        StorePath storePath = storageClient.uploadFile(file.getInputStream(), file.getSize(),
        FilenameUtils.getExtension(file.getOriginalFilename()), null);
        return fdfsProperties.getDomain() + "/" + storePath.getFullPath();
    }

    @Override
    public String uploadImage(String base64, String fileName, String fileExt) throws Exception {
        ByteArrayInputStream is = new ByteArrayInputStream(Base64Utils.decodeFromString(base64));
        StorePath storePath = storageClient.uploadFile(is, is.available(), fileExt, null);
        return fdfsProperties.getDomain() + "/" + storePath.getFullPath();
    }

    @Override
    public boolean isUploadedFile(String url) {
        return url != null && url.startsWith(fdfsProperties.getDomain());
    }
}
