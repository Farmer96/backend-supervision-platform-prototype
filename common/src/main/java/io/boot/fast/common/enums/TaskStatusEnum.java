package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

import java.util.Arrays;

/**
 * 任务状态
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.TASK_STATUS, typeName = "任务状态")
public enum TaskStatusEnum implements EnumDict {
    DRAFT(601, "未初始化"),
    APPROVAL(602, "审批中"),
    NOT_PERFORMED(603, "待进行"),
    PERFORMED(604, "进行中"),
    PAUSE(605, "已暂停"),
    END(606, "已结束"),
    ;

    private Integer status;
    private String msg;

    TaskStatusEnum(Integer status, String msg) {
        this.status = status;
        this.msg = msg;
    }

    /**
     * 根据字符串获取枚举
     *
     * @param status
     * @return
     */
    public static TaskStatusEnum getByEnum(Integer status) {
        TaskStatusEnum taskStatusEnum = Arrays.stream(TaskStatusEnum.values()).filter(w -> w.getStatus().equals(status)).findFirst().orElse(null);
        return taskStatusEnum;
    }

    @Override
    public String getDictCode() {
        return this.status + "";
    }

    @Override
    public String getDictLabel() {
        return this.msg;
    }

    @Override
    public int getIntCode() {
        return this.status;
    }


}
