package io.boot.fast.common.enums.dict;

import java.lang.annotation.*;

/**
 * 枚举字典类型
 *
 * @author qq
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface EnumDictType {

    /**
     * 字典类型编码
     */
    String typeCode();

    /**
     * 字典名称
     */
    String typeName();
}
