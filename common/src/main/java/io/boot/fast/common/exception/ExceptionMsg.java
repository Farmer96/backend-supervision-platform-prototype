package io.boot.fast.common.exception;

/**
 * 异常信息
 *
 * @author qq on 2021/11/17
 */
public interface ExceptionMsg {

    /**
     * 错误码
     *
     * @return code
     */
    int getCode();

    /**
     * 错误信息
     *
     * @return message
     */
    String getMessage();

    /**
     * 错误信息详情
     *
     * @return detail
     */
    default String getMessageDetail() {
        return getMessage();
    }

}
