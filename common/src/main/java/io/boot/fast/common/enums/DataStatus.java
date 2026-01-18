package io.boot.fast.common.enums;

import io.boot.fast.common.extension.JList;
import lombok.Getter;

/**
 * 数据状态
 *
 * @author admin
 */
@Getter
public enum DataStatus {
    /**
     *
     */
    OK("0", 0, "正常"),
    DISABLE("1", 1, "停用"),
    DELETED("2", 2, "删除"),
    ;

    private final String code;
    private final int codeInt;
    private final String info;

    DataStatus(String code, int codeInt, String info) {
        this.code = code;
        this.codeInt = codeInt;
        this.info = info;
    }

    public static DataStatus from(String code) {
        if (code == null) {
            return null;
        }
        return JList.from(DataStatus.values()).where(x -> x.getCode().equals(code)).firstOrNull();
    }

    public static DataStatus from(Integer code) {
        if (code == null) {
            return null;
        }
        return JList.from(DataStatus.values()).where(x -> x.getCodeInt() == code).firstOrNull();
    }

}
