package io.boot.fast.common.exception;

import io.boot.fast.common.constant.HttpStatus;

/**
 * @author qq on 2021/11/23
 */
public class RemoteBusinessException extends BaseException {

    private String originResponse;

    public RemoteBusinessException(String message, String originResponse) {
        super(HttpStatus.REMOTE_BUSINESS_ERROR, message);
        this.originResponse = originResponse;
    }

    public String getOriginResponse() {
        return originResponse;
    }

    public void setOriginResponse(String originResponse) {
        this.originResponse = originResponse;
    }
}
