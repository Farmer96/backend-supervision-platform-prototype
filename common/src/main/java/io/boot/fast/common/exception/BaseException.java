package io.boot.fast.common.exception;

import io.boot.fast.common.constant.HttpStatus;
import io.boot.fast.common.utils.MessageUtils;
import io.boot.fast.common.utils.StringUtils;

/**
 * 基础异常
 *
 * @author admin
 */
public class BaseException extends RuntimeException implements ExceptionMsg {

    private static final long serialVersionUID = 1L;

    /**
     * 错误码
     */
    private int code = HttpStatus.ERROR1;

    /**
     * 错误提示
     */
    private String message = "系统内部错误";

    /**
     * 错误明细，日志记录
     */
    private String messageDetail = "系统内部错误";

    public BaseException() {

    }

    public BaseException(String code, Object[] args) {
        String message = MessageUtils.message(code, args);
        if (StringUtils.isEmpty(message)) {
            return;
        }
        this.message = message;
        this.messageDetail = this.message;
    }

    public BaseException(String message, Throwable e) {
        super(message, e);
        this.message = message;
        this.messageDetail = message;
    }

    public BaseException(String message) {
        super(message);
        this.message = message;
        this.messageDetail = message;
    }

    public BaseException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
        this.messageDetail = message;
    }

    public BaseException(String message, String detailMessage) {
        super(detailMessage);
        this.message = message;
        this.messageDetail = detailMessage;
    }

    public BaseException(ExceptionMsg msg) {
        this(msg.getCode(), msg.getMessage(), msg.getMessageDetail());
    }

    public BaseException(int code, String message, String detailMessage) {
        super(detailMessage);
        this.code = code;
        this.message = message;
        this.messageDetail = detailMessage;
    }

    public BaseException(ExceptionMsg msg, Throwable e) {
        this(msg.getCode(), msg.getMessage(), msg.getMessageDetail(), e);
    }

    public BaseException(int code, String message, String detailMessage, Throwable e) {
        super(detailMessage, e);
        this.code = code;
        this.message = message;
        this.messageDetail = detailMessage;
    }


    @Override
    public int getCode() {
        return this.code;
    }

    @Override
    public String getMessage() {
        return this.message;
    }

    @Override
    public String getMessageDetail() {
        return this.messageDetail;
    }

    protected void setCode(int code) {
        this.code = code;
    }

    protected void setMessage(String message) {
        this.message = message;
    }

    protected void setMessageDetail(String messageDetail) {
        this.messageDetail = messageDetail;
    }
}