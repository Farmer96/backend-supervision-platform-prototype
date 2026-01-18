package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/**
 * @author qq
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.TASK_DATA_VALIDATION, typeName = "任务日志校验码")
public enum TaskDataValidation implements EnumDict {
    CODE900("900", "车辆违规采集"),
    CODE1000("1000", "采集轨迹点没有在围栏范围"),
    CODE1001("1001", "轨迹点没有进行加偏"),
    CODE1002("1002", "轨迹错误"),
    CODE2000("2000", "视频没有进行脱密"),
    CODE2001("2001", "视频没有进行加密"),
    CODE3000("3000", "图片没有进行脱密"),
    CODE3001("3001", "图片没有进行加密"),
    ;

    private final String code;
    private final String text;

    TaskDataValidation(String code, String text) {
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
