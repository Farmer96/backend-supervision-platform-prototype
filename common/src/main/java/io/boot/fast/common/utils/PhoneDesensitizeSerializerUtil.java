package io.boot.fast.common.utils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

/**
 * 手机号脱敏序列化器
 * 将 13812345678 转换为 138****5678
 */
@Slf4j
public class PhoneDesensitizeSerializerUtil extends JsonSerializer<String> {

    @Override
    public void serialize(String phone, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (phone == null) {
            gen.writeNull();
            return;
        }

        // 判断是否为标准的11位手机号，如果是则脱敏，否则原样输出（防止把其他数字串错误脱敏）
        if (phone.matches("^1[3-9]\\d{9}$")) {
            String masked = phone.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
            gen.writeString(masked);
        } else {
            // 如果不是手机号格式（例如错误码、其他字段），直接输出原值
            gen.writeString(phone);
        }
    }
}
