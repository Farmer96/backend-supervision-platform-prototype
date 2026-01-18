package io.boot.fast.common.utils;

import io.boot.fast.common.config.ProjectConfig;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

public class FileConverterUtil {

    public static File multipartToFile(MultipartFile multipartFile) throws IOException {
       // String savePath = "target/path/"; // 替换为实际的目标路径
        String projectDir = ProjectConfig.getProfile();
        // 1. 创建基础路径
        Path baseDir = Paths.get(Objects.requireNonNull(projectDir));
        // 2. 创建自动命名的子目录 (按项目/数据类型/日期)
        String dateStr = new SimpleDateFormat("yyyyMMdd").format(new Date());
        Path outputDir = EnhancedShapefileExporterUtil.createAutoNamedDirectory(
                baseDir,
                "TaskFence",
                dateStr
        );
        String fileName = multipartFile.getOriginalFilename();
        String savePath = String.valueOf(new File(outputDir.toUri()));
        if (fileName == null) {
            throw new IllegalArgumentException("文件名为空");
        }

        File targetFile = new File(savePath, fileName);

        try (FileOutputStream fos = new FileOutputStream(targetFile)) {
            fos.write(multipartFile.getBytes());
        }

        return targetFile;
    }
}
