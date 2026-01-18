package io.boot.fast.common.enums.dict;

/**
 * 枚举字典
 *
 * @author qq
 */
public interface EnumDict {
    /**
     * 字典编码
     */
    String getDictCode();

    /**
     * 字典值
     */
    String getDictLabel();

    /**
     * 获取数字型的字典编码
     */
    default int getIntCode() {
        return Integer.parseInt(getDictCode());
    }
}
