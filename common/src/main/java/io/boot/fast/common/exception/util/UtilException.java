package io.boot.fast.common.exception.util;

import io.boot.fast.common.exception.BaseException;

/**
 * 工具类异常
 *
 * @author admin
 */
public class UtilException extends BaseException {
    private static final long serialVersionUID = 1L;

    public UtilException(Throwable e) {
        super(e.getMessage(), e);
    }

    public UtilException(String message) {
        super(message);
    }

    public UtilException(String message, Throwable throwable) {
        super(message, throwable);
    }
}
