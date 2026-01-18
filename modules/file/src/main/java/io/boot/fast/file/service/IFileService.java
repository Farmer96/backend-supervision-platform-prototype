package io.boot.fast.file.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传接口
 *
 * @author admin
 */
public interface IFileService {
    /**
     * 文件上传接口
     *
     * @param file 上传的文件
     * @return 访问地址
     * @throws Exception e
     */
    String uploadFile(MultipartFile file) throws Exception;

    /*
     * 文件上传接口-Plus
     */
    String uploadFilePlus(MultipartFile file) throws Exception;

    /**
     * 图片上传接口
     *
     * @param base64 上传的图片base64
     * @return 访问地址
     * @throws Exception e
     */
    String uploadImage(String base64, String fileName, String fileExt) throws Exception;

    /**
     * 是否本系统上传的文件
     *
     * @param url 文件地址
     * @return bool
     */
    boolean isUploadedFile(String url);

}
