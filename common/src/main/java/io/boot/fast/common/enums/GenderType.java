package io.boot.fast.common.enums;

import io.boot.fast.common.extension.JList;
import lombok.Getter;

/**
 * @author qq on 2021/12/17
 */
@Getter
public enum GenderType {
    NONE(0, "未知", ""),
    MALE(1, "男", "M"),
    FEMALE(2, "女", "F"),
    ;

    GenderType(int code, String text, String simple) {
        this.code = code;
        this.text = text;
        this.simple = simple;
    }

    private final int code;
    private final String text;
    private final String simple;

    public static GenderType from(Integer code) {
        if (code == null) {
            return NONE;
        }
        return JList.from(GenderType.values()).where(x -> x.getCode() == code).firstOrElse(() -> NONE);
    }

    public static GenderType fromSimple(String simple) {
        return JList.from(GenderType.values()).where(x -> x.getSimple().equalsIgnoreCase(simple)).firstOrElse(() -> NONE);
    }

    public static GenderType fromText(String text) {
        return JList.from(GenderType.values()).where(x -> x.getText().equalsIgnoreCase(text)).firstOrElse(() -> NONE);
    }
}
