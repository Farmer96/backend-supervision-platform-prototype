package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

import java.util.Arrays;

/**
 * 流程信息表状态
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.FLOW_PROCESS_STATUS, typeName = "流程状态")
public enum FlowProcessStatusEnum implements EnumDict {
    //状态,APPROVAL:审批中,RETURN:退回,COMPLETE:完成,CANCEL:已取消
    APPROVAL(301, "申请已提交"),
    RETURN(302, "申请驳回"),
    COMPLETE(303, "申请通过"),
    ;

    private Integer status;

    private String msg;

    FlowProcessStatusEnum(Integer status, String msg) {
        this.status = status;
        this.msg = msg;
    }

    /**
     * 根据字符串获取枚举
     *
     * @param status
     * @return
     */
    public static FlowProcessStatusEnum getByStatus(Integer status) {
        FlowProcessStatusEnum flowBusinessTypeEnum = Arrays.stream(FlowProcessStatusEnum.values()).filter(w -> w.getStatus().equals(status)).findFirst().orElse(null);
        return flowBusinessTypeEnum;
    }

    @Override
    public String getDictCode() {
        return this.status + "";
    }

    @Override
    public String getDictLabel() {
        return this.msg;
    }
}
