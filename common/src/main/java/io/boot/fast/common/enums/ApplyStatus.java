package io.boot.fast.common.enums;

import lombok.Getter;

@Getter
public enum ApplyStatus {
    PENDING_APPROVAL(0, "待审批"),
    APPROVED(1, "已通过"),
    REJECTED(2, "未通过");

    private final Integer value;
    private final String desc;

    ApplyStatus(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

}
