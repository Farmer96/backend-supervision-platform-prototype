package io.boot.fast.resttemplate.core;

import io.boot.fast.common.exception.ValidateException;
import org.springframework.lang.NonNull;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 验证参数
 *
 * @author qq on 2021/11/18
 */
public interface ValidationParam extends BaseParam {

    /**
     * 验证
     */
    void validate();

    /**
     * 验证
     *
     * @param invalid 是否不通过
     * @param message 不通过提示
     * @return this
     * @throws ValidateException 验证异常
     */
    default ValidationParam validate(Supplier<Boolean> invalid, String message) throws ValidateException {
        if (invalid.get()) {
            throw new ValidateException(message);
        }
        return this;
    }


    /**
     * 非空验证
     *
     * @param collection 集合
     * @param message    为空时的提示
     * @return this
     * @throws ValidateException 验证异常
     */
    default ValidationParam notEmpty(Collection<?> collection, String message) throws ValidateException {
        return validate(() -> collection == null || collection.isEmpty(), message);
    }

    /**
     * 非空验证
     *
     * @param map     map
     * @param message 为空时的提示
     * @return this
     * @throws ValidateException 验证异常
     */
    default ValidationParam notEmpty(Map<?, ?> map, String message) throws ValidateException {
        return validate(() -> map == null || map.isEmpty(), message);
    }

    /**
     * 非空验证
     *
     * @param value   值
     * @param message 为空时的提示
     * @return this
     * @throws ValidateException 验证异常
     */
    default ValidationParam notEmpty(String value, String message) throws ValidateException {
        return validate(() -> !StringUtils.hasText(value), message);
    }

    /**
     * 非空验证
     *
     * @param value   值
     * @param message 为空时的提示
     * @return this
     * @throws ValidateException 验证异常
     */
    default ValidationParam notNull(Object value, String message) throws ValidateException {
        return validate(() -> value == null, message);
    }

    /**
     * 默认不能为空时的提示
     *
     * @param key 参数名
     * @return 为空时的提示
     */
    default String notNullMessage(@NonNull String... key) {
        return "接口参数[" + String.join(",", key) + "]不能为空";
    }

    /**
     * 默认不能同时为空时的提示
     *
     * @param key 参数名
     * @return 同时为空时的提示
     */
    default String notNullAtTheSameTimeMessage(@NonNull String... key) {
        return "接口参数[" + String.join(",", key) + "]不能同时为空";
    }

    /**
     * 默认参数不合规范的提示
     *
     * @param key   参数名
     * @param value 参数值
     * @return 非法提示
     */
    default String illegalMessage(@NonNull String key, String value) {
        return "接口参数[" + key + "]值[" + value + "]非法";
    }
}
