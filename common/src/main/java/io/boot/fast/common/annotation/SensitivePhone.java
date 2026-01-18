package io.boot.fast.common.annotation;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.boot.fast.common.utils.PhoneDesensitizeSerializerUtil;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 手机号脱敏注解
 * 标记在字段上，返回 JSON 时自动脱敏
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside // 这个注解表示它内部包含的 Jackson 注解应该被识别
@JsonSerialize(using = PhoneDesensitizeSerializerUtil.class)
public @interface SensitivePhone {

}
