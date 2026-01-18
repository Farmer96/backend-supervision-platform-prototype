package io.boot.fast.common.exception.file;


import io.boot.fast.common.exception.BaseException;

/**
 * 文件信息异常类
 *
 * @author admin
 */
public class FileException extends BaseException {
    private static final long serialVersionUID = 1L;

    public FileException(String code, Object[] args) {
        super(code,args);
    }

    public FileException(String message) {
        super(message);
    }
}
