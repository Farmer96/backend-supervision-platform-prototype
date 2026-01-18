package io.boot.fast.common.enums;
import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;
/*
 * task_log_error_type
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.TASK_LOG_ERROR_TYPE, typeName = "任务日志异常类型")
public enum TaskLogErrorType implements EnumDict {
    GJSJERROR(10, "采集环节异常"),
    SPSJYC(20, "视频数据异常"),
    TPSJYC(30, "图片数据异常"),
    GJYC(90, "全局异常")
    ;
    private final int code;
    private final String text;

    TaskLogErrorType(int code, String text) {
        this.code = code;
        this.text = text;
    }

    public String getStringCode() {
        return code + "";
    }


    @Override
    public String getDictCode() {
        return this.code + "";
    }

    @Override
    public String getDictLabel() {
        return this.text;
    }

    @Override
    public int getIntCode() {
        return this.code;
    }
}
