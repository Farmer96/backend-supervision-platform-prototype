package io.boot.fast.common.exception;

import io.boot.fast.common.constant.HttpStatus;

/**
 * 基础捕获异常
 *
 * @author admin
 */
public class BaseThrowException extends Exception implements ExceptionMsg {

    private static final long serialVersionUID = 1L;

    /**
     * 错误码
     */
    private int code = HttpStatus.ERROR2;

    /**
     * 错误提示
     */
    private String message = "未知异常";

    /**
     * 错误明细，日志记录
     */
    private String messageDetail = "未知异常";

    public BaseThrowException() {

    }

    public BaseThrowException(String message, Throwable e) {
        super(message, e);
        this.message = message;
        this.messageDetail = message;
    }

    public BaseThrowException(String message) {
        super(message);
        this.message = message;
        this.messageDetail = message;
    }

    public BaseThrowException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
        this.messageDetail = message;
    }

    public BaseThrowException(String message, String detailMessage) {
        super(detailMessage);
        this.message = message;
        this.messageDetail = detailMessage;
    }

    public BaseThrowException(ExceptionMsg msg) {
        this(msg.getCode(), msg.getMessage(), msg.getMessageDetail());
    }

    public BaseThrowException(int code, String message, String detailMessage) {
        super(detailMessage);
        this.code = code;
        this.message = message;
        this.messageDetail = detailMessage;
    }

    public BaseThrowException(ExceptionMsg msg, Throwable e) {
        this(msg.getCode(), msg.getMessage(), msg.getMessageDetail(), e);
    }

    public BaseThrowException(int code, String message, String detailMessage, Throwable e) {
        super(detailMessage, e);
        this.code = code;
        this.message = message;
        this.messageDetail = detailMessage;
    }

    public BusinessException toBusiness() {
        return new BusinessException(this, this);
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