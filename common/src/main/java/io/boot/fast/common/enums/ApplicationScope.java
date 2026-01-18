package io.boot.fast.common.enums;

import io.boot.fast.common.constant.DictTypeConstants;
import io.boot.fast.common.enums.dict.EnumDict;
import io.boot.fast.common.enums.dict.EnumDictType;
import lombok.Getter;

@Getter
@EnumDictType(typeCode = DictTypeConstants.APPLICATION_SCOPE, typeName = "应用范围")
public enum ApplicationScope implements EnumDict {
    VEHICLE(0, "车端"), CLOUD(1, "云端"),  VEHICLE_CLOUD(2, "车云端"),CLOUD_CLOUD(3, "云云端");
    private final int code;
    private final String label;

    ApplicationScope(int code, String text) {
        this.code = code;
        this.label = text;
    }

    @Override
    public String getDictCode() {
        return getCode() + "";
    }

    @Override
    public String getDictLabel() {
        return getLabel();
    }
}
