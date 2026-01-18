package io.boot.fast.common.utils.file;

import io.boot.fast.common.config.ProjectConfig;
import io.boot.fast.common.utils.DateUtil;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.common.utils.uuid.IdUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 文件处理工具类
 *
 * @author admin
 */
public class FileUtils {
    /**
     * 字符常量：斜杠 {@code '/'}
     */
    public static final char SLASH = '/';

    /**
     * 字符常量：反斜杠 {@code '\\'}
     */
    public static final char BACKSLASH = '\\';

    public static String FILENAME_PATTERN = "[a-zA-Z0-9_\\-\\|\\.\\u4e00-\\u9fa5]+";

    /**
     * 输出指定文件的byte数组
     *
     * @param filePath 文件路径
     * @param os       输出流
     * @return
     */
    public static void writeBytes(String filePath, OutputStream os) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new FileNotFoundException(filePath);
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] b = new byte[1024];
            int length;
            while ((length = fis.read(b)) > 0) {
                os.write(b, 0, length);
            }
        } finally {
            IOUtils.close(os);
        }
    }

    /**
     * 将文件转化为流字符串
     *
     * @param filePath
     * @return
     * @throws IOException
     */
    public static byte[] fileToBytes(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new FileNotFoundException(filePath);
        }
        try (FileInputStream fis = new FileInputStream(file); BufferedInputStream bis = new BufferedInputStream(fis)) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            int c = bis.read();
            while (c != -1) {
                baos.write(c);
                c = bis.read();
            }
            return baos.toByteArray();
        }
    }

    /**
     * 写数据到文件中
     *
     * @param data 数据
     * @return 目标文件
     * @throws IOException IO异常
     */
    public static String writeImportBytes(byte[] data) throws IOException {
        return writeBytes(data, ProjectConfig.getImportPath());
    }

    /**
     * 写数据到文件中
     *
     * @param data      数据
     * @param uploadDir 目标文件
     * @return 目标文件
     * @throws IOException IO异常
     */
    public static String writeBytes(byte[] data, String uploadDir) throws IOException {
        String pathName = "";
        String extension = getFileExtendName(data);
        pathName = DateUtil.datePath() + "/" + IdUtils.fastUUID() + "." + extension;
        File file = FileUploadUtils.getAbsoluteFile(uploadDir, pathName);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(data);
        }
        return FileUploadUtils.getPathFileName(uploadDir, pathName);
    }

    /**
     * 删除文件
     *
     * @param filePath 文件
     * @return
     */
    public static boolean deleteFile(String filePath) {
        boolean flag = false;
        File file = new File(filePath);
        // 路径为文件且不为空则进行删除
        if (file.isFile() && file.exists()) {
            flag = file.delete();
        }
        return flag;
    }

    /**
     * 文件名称验证
     *
     * @param filename 文件名称
     * @return true 正常 false 非法
     */
    public static boolean isValidFilename(String filename) {
        return filename.matches(FILENAME_PATTERN);
    }

    /**
     * 检查文件是否可下载
     *
     * @param resource 需要下载的文件
     * @return true 正常 false 非法
     */
    public static boolean checkAllowDownload(String resource) {
        // 禁止目录上跳级别
        if (StringUtils.contains(resource, "..")) {
            return false;
        }

        // 检查允许下载的文件规则
        if (ArrayUtils.contains(MimeTypeUtils.DEFAULT_ALLOWED_EXTENSION, FileTypeUtils.getFileType(resource))) {
            return true;
        }

        // 不在允许下载的文件规则
        return false;
    }

    /**
     * 下载文件名重新编码
     *
     * @param request  请求对象
     * @param fileName 文件名
     * @return 编码后的文件名
     */
    public static String setFileDownloadHeader(HttpServletRequest request, String fileName) throws UnsupportedEncodingException {
        final String agent = request.getHeader("USER-AGENT");
        String enc = "utf-8";
        String filename = fileName;
        if (agent.contains("MSIE")) {
            // IE浏览器
            filename = URLEncoder.encode(filename, enc);
            filename = filename.replace("+", " ");
        } else if (agent.contains("Firefox")) {
            // 火狐浏览器
            filename = new String(fileName.getBytes(), "ISO8859-1");
        } else if (agent.contains("Chrome")) {
            // google浏览器
            filename = URLEncoder.encode(filename, enc);
        } else {
            // 其它浏览器
            filename = URLEncoder.encode(filename, enc);
        }
        return filename;
    }

    /**
     * 下载文件名重新编码
     *
     * @param response     响应对象
     * @param realFileName 真实文件名
     * @return
     */
    public static void setAttachmentResponseHeader(HttpServletResponse response, String realFileName) throws UnsupportedEncodingException {
        String percentEncodedFileName = percentEncode(realFileName);

        StringBuilder contentDispositionValue = new StringBuilder();
        contentDispositionValue.append("attachment; filename=")
                .append(percentEncodedFileName)
                .append(";")
                .append("filename*=")
                .append("utf-8''")
                .append(percentEncodedFileName);

        //response.addHeader("Access-Control-Allow-Origin", "*");
        response.addHeader("Access-Control-Expose-Headers", "Content-Disposition,download-filename");
        response.setHeader("Content-disposition", contentDispositionValue.toString());
        response.setHeader("download-filename", percentEncodedFileName);
    }

    /**
     * 百分号编码工具方法
     *
     * @param s 需要百分号编码的字符串
     * @return 百分号编码后的字符串
     */
    public static String percentEncode(String s) throws UnsupportedEncodingException {
        String encode = URLEncoder.encode(s, StandardCharsets.UTF_8.toString());
        return encode.replace("\\+", "%20");
    }

    /**
     * 获取图像后缀
     *
     * @param photoByte 图像数据
     * @return 后缀名
     */
    public static String getFileExtendName(byte[] photoByte) {
        String strFileExtendName = "jpg";
        if ((photoByte[0] == 71) && (photoByte[1] == 73) && (photoByte[2] == 70) && (photoByte[3] == 56)
                && ((photoByte[4] == 55) || (photoByte[4] == 57)) && (photoByte[5] == 97)) {
            strFileExtendName = "gif";
        } else if ((photoByte[6] == 74) && (photoByte[7] == 70) && (photoByte[8] == 73) && (photoByte[9] == 70)) {
            strFileExtendName = "jpg";
        } else if ((photoByte[0] == 66) && (photoByte[1] == 77)) {
            strFileExtendName = "bmp";
        } else if ((photoByte[1] == 80) && (photoByte[2] == 78) && (photoByte[3] == 71)) {
            strFileExtendName = "png";
        }
        return strFileExtendName;
    }

    /**
     * 返回文件名
     *
     * @param filePath 文件
     * @return 文件名
     */
    public static String getName(String filePath) {
        if (null == filePath) {
            return null;
        }
        int len = filePath.length();
        if (0 == len) {
            return filePath;
        }
        if (isFileSeparator(filePath.charAt(len - 1))) {
            // 以分隔符结尾的去掉结尾分隔符
            len--;
        }

        int begin = 0;
        char c;
        for (int i = len - 1; i > -1; i--) {
            c = filePath.charAt(i);
            if (isFileSeparator(c)) {
                // 查找最后一个路径分隔符（/或者\）
                begin = i + 1;
                break;
            }
        }

        return filePath.substring(begin, len);
    }

    /**
     * 是否为Windows或者Linux（Unix）文件分隔符<br>
     * Windows平台下分隔符为\，Linux（Unix）为/
     *
     * @param c 字符
     * @return 是否为Windows或者Linux（Unix）文件分隔符
     */
    public static boolean isFileSeparator(char c) {
        return SLASH == c || BACKSLASH == c;
    }

    /**
     * 判断文件是否为空
     * @param multipartFile 上传的文件
     * @return true-表示文件为空文件
     */
    public static boolean isEmptyFile(MultipartFile multipartFile) {
        if (multipartFile == null || multipartFile.getSize() == 0) {
            return true;
        }

        String fileName = multipartFile.getOriginalFilename();
        if (fileName == null) {
            return true;
        }

        String extension = fileName.toLowerCase().substring(fileName.lastIndexOf(".") + 1);
        switch (extension) {
            case "txt":
            case "pdf":
                // 对于文本文件和PDF，可以通过读取内容判断是否为空
                try (InputStream is = multipartFile.getInputStream()) {
                    return is.read() == -1;
                } catch (IOException e) {
                    return true;
                }
            case "docx":
                return isWordFileEmpty(multipartFile);
            case "xlsx":
                return isExcelFileEmpty(multipartFile);
            case "doc":
                return multipartFile.getSize() == 0;
                // 使用HWPF处理旧版Word文件
               // return isWord97FileEmpty(multipartFile);
            case "xls":
                // 使用HSSFWorkbook处理旧版Excel文件
                return isExcel97FileEmpty(multipartFile);
            default:
                return multipartFile.getSize() == 0;
        }
    }

    /**
     * 判断Word文件是否为空
     * @param multipartFile 上传的文件
     * @return true-表示文件为空文件
     */
    private static boolean isWordFileEmpty(MultipartFile multipartFile) {
        InputStream is = null;
        XWPFDocument document = null;
        try {
            is = multipartFile.getInputStream();
            document = new XWPFDocument(is);

            // 检查段落
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                if (!paragraph.getText().trim().isEmpty()) {
                    return false;
                }
            }

            // 检查表格
            for (XWPFTable table : document.getTables()) {
                for (XWPFTableRow row : table.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        if (!cell.getText().trim().isEmpty()) {
                            return false;
                        }
                    }
                }
            }

            return true;
        } catch (IOException e) {
            return true;
        } finally {
            try {
                if (is != null) {
                    is.close();
                }
                if (document != null) {
                    document.close();
                }
            } catch (IOException e) {
                // 处理关闭异常
            }
        }
    }

    /**
     * 判断Excel文件是否为空
     * @param multipartFile 上传的文件
     * @return true-表示文件为空文件
     */
    private static boolean isExcelFileEmpty(MultipartFile multipartFile) {
        InputStream is = null;
        XSSFWorkbook workbook = null;
        try {
            is = multipartFile.getInputStream();
            workbook = new XSSFWorkbook(is);

            int numberOfSheets = workbook.getNumberOfSheets();
            for (int i = 0; i < numberOfSheets; i++) {
                XSSFSheet sheet = workbook.getSheetAt(i);
                if (sheet.getLastRowNum() < 0) {
                    continue;
                }

                for (int j = sheet.getFirstRowNum(); j <= sheet.getLastRowNum(); j++) {
                    XSSFRow row = sheet.getRow(j);
                    if (row == null) {
                        continue;
                    }

                    for (int k = 0; k < row.getLastCellNum(); k++) {
                        XSSFCell cell = row.getCell(k);
                        if (cell != null && cell.getCellType() != CellType.BLANK) {
                            return false;
                        }
                    }
                }
            }

            return true;
        } catch (IOException e) {
            return true;
        } finally {
            try {
                if (is != null) {
                    is.close();
                }
                if (workbook != null) {
                    workbook.close();
                }
            } catch (IOException e) {
                // 处理关闭异常
            }
        }
    }

    /**
     * 判断Excel97文件是否为空
     * @param multipartFile 上传的文件
     * @return true-表示文件为空文件
     */
    public static boolean isExcel97FileEmpty(MultipartFile multipartFile) {
        InputStream is = null;
        HSSFWorkbook workbook = null;
        try {
            is = multipartFile.getInputStream();
            workbook = new HSSFWorkbook(is);
            // 检查所有工作表
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                org.apache.poi.hssf.usermodel.HSSFSheet sheet = workbook.getSheetAt(i);
                if (sheet.getLastRowNum() > 0) {
                    return false; // 文件不为空
                }
                // 检查是否至少有一行有内容
                for (int j = 0; j <= sheet.getLastRowNum(); j++) {
                    org.apache.poi.hssf.usermodel.HSSFRow row = sheet.getRow(j);
                    if (row != null) {
                        for (int k = 0; k < row.getLastCellNum(); k++) {
                            org.apache.poi.hssf.usermodel.HSSFCell cell = row.getCell(k);
                            if (cell != null && cell.getCellType() != org.apache.poi.ss.usermodel.CellType.BLANK) {
                                return false; // 文件不为空
                            }
                        }
                    }
                }
            }
            return true; // 文件为空
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 判断Word97文件是否为空
     * @param multipartFile 上传的文件
     * @return true-表示文件为空文件
     */
    public static boolean isWord97FileEmpty(MultipartFile multipartFile) {
        try (InputStream is = multipartFile.getInputStream();
             HWPFDocument workbook = new HWPFDocument(is)) {

            String documentText = workbook.getDocumentText().trim();
            return documentText.isEmpty();

        } catch (IOException e) {
            System.err.println("读取Word文件时出错: " + e.getMessage());
            return true;
        }
    }
}
