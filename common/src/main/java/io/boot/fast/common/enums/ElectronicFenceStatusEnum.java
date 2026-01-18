package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

import java.util.Arrays;

/**
 * 围栏状态
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.WL_STATUS, typeName = "围栏状态")
public enum ElectronicFenceStatusEnum implements EnumDict {
//    DRAFT(201, "未初始化"),
    USABLE(202, "已使用"),
    NOT_USABLE(203, "未使用"),
//    APPROVAL(204, "审批中"),
    ;

    private Integer status;
    private String msg;

    ElectronicFenceStatusEnum(Integer status, String msg) {
        this.status = status;
        this.msg = msg;
    }

    /**
     * 根据字符串获取枚举
     *
     * @param status
     * @return
     */
    public static ElectronicFenceStatusEnum getByEnum(Integer status) {
        ElectronicFenceStatusEnum electronicFenceStatusEnum = Arrays.stream(ElectronicFenceStatusEnum.values()).filter(w -> w.getStatus().equals(status)).findFirst().orElse(null);
        return electronicFenceStatusEnum;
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
