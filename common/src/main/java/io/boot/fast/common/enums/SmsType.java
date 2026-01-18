package io.boot.fast.common.enums;

import lombok.Getter;

/**
 * @author qq on 2022/1/5
 */
@Getter
public enum SmsType {
    /**
     *
     */
    USER_LOGIN(0, "用户快捷登录"),
    USER_DELETE(1, "用户注销"),
    USER_FORGET_PASSWORD(2, "用户忘记密码"),
    ;

    SmsType(int code, String text) {
        this.code = code;
        this.text = text;
    }

    private final int code;
    private final String text;

}
