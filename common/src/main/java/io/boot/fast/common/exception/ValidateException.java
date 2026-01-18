package io.boot.fast.common.exception;

import io.boot.fast.common.constant.HttpStatus;

/**
 * @author qq on 2021/11/18
 */
public class ValidateException extends BaseThrowException {

    public ValidateException(String msg) {
        super(HttpStatus.REMOTE_PARAM_ERROR, msg);
    }

}
