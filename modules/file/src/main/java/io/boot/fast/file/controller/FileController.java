package io.boot.fast.file.controller;

import io.boot.fast.common.domain.R;
import io.boot.fast.common.utils.file.FileUtils;
import io.boot.fast.file.domain.FileVo;
import io.boot.fast.file.utils.FileServiceHolder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件请求处理
 *
 * @author admin
 */
@RestController
@Api(tags = "文件接口")
public class FileController {
    private static final Logger log = LoggerFactory.getLogger(FileController.class);

    /**
     * 文件上传请求
     */
    @PostMapping(value = "/api/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiOperation(value = "文件上传", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<FileVo> upload(@RequestPart MultipartFile file) {
        try {
            // 判断文件是否是空文件
            if (FileUtils.isEmptyFile(file)) {
                // 文件为空，返回错误信息
                return R.error("文件大小为0，请确认是否是空文件");
            }
            // 上传并返回访问地址
            String url = FileServiceHolder.getDefault().uploadFile(file);
            FileVo fileVo = new FileVo();
            fileVo.setName(FileUtils.getName(url));
            fileVo.setUrl(url);
            return R.success(fileVo);
        } catch (Exception e) {
            log.error("上传文件失败", e);
            return R.error(e.getMessage());
        }
    }

    /**
     * 文件上传请求1(保存文件名在最后)
     */
    @PostMapping(value = "/api/uploadPlus", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ApiOperation(value = "文件上传-文件名在最后", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<FileVo> uploadPlus(@RequestPart MultipartFile file) {
        try {
            // 判断文件是否是空文件
            if (file.getSize() == 0 || file.getBytes().length == 0 || file.getInputStream().read() == -1){
                return R.error("文件大小为0，请确认是否是空文件");
            }
            // 上传并返回访问地址
            String url = FileServiceHolder.getDefault().uploadFilePlus(file);
            FileVo fileVo = new FileVo();
            fileVo.setName(FileUtils.getName(url));
            fileVo.setUrl(url);
            return R.success(fileVo);
        } catch (Exception e) {
            log.error("上传文件失败", e);
            return R.error(e.getMessage());
        }
    }
}