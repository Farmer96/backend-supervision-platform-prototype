package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

/**
 * 任务数据类型
 *
 * @author qq
 */
@Getter
@EnumDictType(typeCode = DictTypeConstants.TASK_FILE_TYPE,typeName = "任务数据类型")
public enum TaskFileType implements EnumDict {
    GEO("300", "轨迹"),
    IMG("301", "图片"),
    VIDEO("302", "视频"),
    PCD("303", "点云"),
    DATA("304", "proto数据集"),
    PRES("305", "感知结果"),
    ;

    private final String code;
    private final String text;

    TaskFileType(String code, String text) {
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
