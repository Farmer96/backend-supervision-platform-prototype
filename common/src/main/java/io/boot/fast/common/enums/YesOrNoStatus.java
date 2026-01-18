package io.boot.fast.common.enums;

import io.boot.fast.common.extension.JList;
import io.boot.fast.common.utils.StringUtils;
import lombok.Getter;

/**
 * 非此即彼状态 0和1
 *
 * @author qq on 2021/12/23
 */
@Getter
public enum YesOrNoStatus {
    /**
     *
     */
    NO(0, false, "N", "非/不可用/不正常/fail"),
    YES(1, true, "Y", "是/可用/正常/success"),
    ;

    YesOrNoStatus(int code, boolean bool, String simple, String text) {
        this.code = code;
        this.bool = bool;
        this.simple = simple;
        this.text = text;
    }

    private final int code;
    private final boolean bool;
    private final String simple;
    private final String text;

    public String getStringCode() {
        return code + "";
    }

    public static YesOrNoStatus from(Integer code) {
        if (code == null) {
            return NO;
        }
        return 0 == code ? NO : YES;
    }

    public static YesOrNoStatus fromStringCode(String code) {
        if (StringUtils.isBlank(code)) {
            return NO;
        }
        return "0".equals(code) ? NO : YES;
    }

    public static YesOrNoStatus fromSimple(String simple) {
        return JList.from(YesOrNoStatus.values()).where(x -> x.getSimple().equalsIgnoreCase(simple)).firstOrNull();
    }

    public static YesOrNoStatus fromBool(boolean bool) {
        return bool ? YES : NO;
    }

    public String getNormalText() {
        return bool ? "正常" : "异常";
    }

    public String getSwitchText() {
        return bool ? "开启" : "关闭";
    }

    public String getComplianceText() {
        return bool ? "合规" : "异常";
    }

    public String getWorkText() {
        return bool ? "工作中" : "空闲";
    }

    public String getFetchText() {
        return bool ? "采集中" : "闲置中";
    }
}
