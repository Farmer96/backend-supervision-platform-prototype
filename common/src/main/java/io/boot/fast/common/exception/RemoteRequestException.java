package io.boot.fast.common.exception;

import io.boot.fast.common.constant.HttpStatus;

/**
 * @author qq on 2021/11/23
 */
public class RemoteRequestException extends BaseThrowException {

    private String originResponse;

    public RemoteRequestException(String message) {
        super(HttpStatus.REMOTE_REQ_ERROR, message);
    }

    public RemoteRequestException(String message, String originResponse) {
        super(HttpStatus.REMOTE_REQ_ERROR, message);
        this.originResponse = originResponse;
    }

    public RemoteRequestException(String message, Throwable e) {
        super(HttpStatus.REMOTE_REQ_ERROR, message, message, e);
    }

    public RemoteRequestException(int code, String message) {
        super(code, message);
    }

    public RemoteRequestException(ExceptionMsg msg) {
        super(msg);
    }

    public String getOriginResponse() {
        return originResponse;
    }

    public void setOriginResponse(String originResponse) {
        this.originResponse = originResponse;
    }
}
