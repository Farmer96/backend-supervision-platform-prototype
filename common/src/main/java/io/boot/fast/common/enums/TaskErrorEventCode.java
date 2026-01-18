package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import io.boot.fast.common.exception.BusinessException;
import lombok.Getter;

@Getter
@EnumDictType(typeCode = DictTypeConstants.TASK_ERROR_EVENT_CODE, typeName = "异常事件类型")
public enum TaskErrorEventCode implements EnumDict{
    EVENT_CODE1("10001", "非法越界采集"),
    EVENT_CODE2("10002", "扰动异常"),
    EVENT_CODE3("10003", "设备篡改"),
    EVENT_CODE4("10004", "字段超范围"),
    EVENT_CODE5("10005", "频率异常"),
    EVENT_CODE6("10006", "非法采集"),
    EVENT_CODE7("10007", "延迟上报（车端）"),
    EVENT_CODE8("10008", "关联错误设备"),
    EVENT_CODE9("10009", "备案不及时"),
    EVENT_CODE10("10010", "字段缺失"),
    EVENT_CODE11("10011", "延迟响应"), //地信判断
    EVENT_CODE12("10012", "材料缺失"),  //没有采集日志
    EVENT_CODE13("10013", "违规出境"), //没有采集日志
    EVENT_CODE14("10014", "数据安全"),
    EVENT_CODE15("10015", "上线国密算法"),
    EVENT_CODE16("10016", "主动检测整改"),
    EVENT_CODE17("10017", "连续6个月零违规"),
    EVENT_CODE18("10018", "参与标准制定"),
    ;

    private final String code;
    private final String text;

    TaskErrorEventCode(String code, String text) {
        this.code = code;
        this.text = text;
    }

    @Override
    public String getDictCode() {
        return this.code;
    }

    @Override
    public String getDictLabel() {
        return this.text;
    }
}
