package io.boot.fast.common.enums;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

/**
 * 工作流审批动作,审批动作,AGREE:同意,RETURN:退回
 */
@Getter
public enum FlowProcessNodeActionEnum {
    AGREE("AGREE", "同意"),
    RETURN("RETURN", "退回"),
    ;

    private String action;
    private String msg;

    FlowProcessNodeActionEnum(String action, String msg) {
        this.action = action;
        this.msg = msg;
    }

    /**
     * 根据字符串获取枚举
     *
     * @param action
     * @return
     */
    public static FlowProcessNodeActionEnum getByAction(String action) {
        FlowProcessNodeActionEnum flowProcessNodeActionEnum = Arrays.stream(FlowProcessNodeActionEnum.values()).filter(w -> StringUtils.equals(w.getAction(), action)).findFirst().orElse(null);
        return flowProcessNodeActionEnum;
    }
}
