package io.boot.fast.common.exception.job;

import io.boot.fast.common.exception.BaseException;

/**
 * 计划策略异常
 *
 * @author admin
 */
public class TaskException extends BaseException {
    private static final long serialVersionUID = 1L;

    private CodeType codeType;

    public TaskException(String msg, CodeType code) {
        this(msg, code, null);
    }

    public TaskException(String msg, CodeType code, Exception nestedEx) {
        super(msg, nestedEx);
        this.codeType = code;
    }

    public CodeType getCodeType() {
        return codeType;
    }

    public enum CodeType {
        TASK_EXISTS, NO_TASK_EXISTS, TASK_ALREADY_STARTED, UNKNOWN, CONFIG_ERROR, TASK_NODE_NOT_AVAILABLE
    }
}