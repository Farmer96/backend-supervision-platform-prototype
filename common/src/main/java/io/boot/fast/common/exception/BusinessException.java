package io.boot.fast.common.exception;

import com.alibaba.fastjson.JSON;

import java.util.HashMap;
import java.util.Map;

/**
 * 业务异常
 *
 * @author admin
 */
public final class BusinessException extends BaseException {
    private static final long serialVersionUID = 1L;

    public BusinessException() {
    }

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, String messageDetail) {
        super(message, messageDetail);
    }

    public BusinessException(String message, Throwable e) {
        super(message, e);
    }

    public BusinessException(String message, int code) {
        this(code, message);
    }

    public BusinessException(int code, String message) {
        super(code, message);
    }

    public BusinessException(ExceptionMsg msg) {
        super(msg);
    }

    public BusinessException(int code, String message, String messageDetail) {
        super(code, message, messageDetail);
    }

    public BusinessException(ExceptionMsg msg, Throwable e) {
        super(msg, e);
    }

    public BusinessException(int code, String message, String messageDetail, Throwable e) {
        super(code, message, messageDetail, e);
    }

    public static class Builder {

        private final Map<String, Object> logParams;
        private final BusinessException businessException;

        private Builder() {
            this.logParams = new HashMap<>();
            this.businessException = new BusinessException();
        }

        private Builder(Throwable e) {
            this.logParams = new HashMap<>();
            this.businessException = new BusinessException(e.getMessage(), e);
        }

        public static Builder create() {
            return new Builder();
        }

        public static Builder create(String message) {
            return new Builder().setMessage(message);
        }

        public static Builder create(Throwable e) {
            return new Builder(e);
        }

        public Builder setCode(int code) {
            businessException.setCode(code);
            return this;
        }

        public Builder setMessage(String message) {
            businessException.setMessage(message);
            return this;
        }

        public Builder addParam(String key, Object value) {
            logParams.put(key, value);
            return this;
        }

        public BusinessException build() {
            businessException.setMessageDetail(createMessageDetail());
            return businessException;
        }

        private String createMessageDetail() {
            if (logParams.isEmpty()) {
                return businessException.getMessage();
            }
            return businessException.getMessage() + "\n-->参数->" + JSON.toJSONString(this.logParams);
        }
    }
}