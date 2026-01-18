package io.boot.fast.common.enums;

import lombok.Getter;
import org.springframework.util.StringUtils;

/**
 * @author qq
 */
@Getter
public enum AuthType {
    USERNAME_PASSWORD("username_password", "账号密码", "Bearer"),
    BASIC("basic", "basic header", "Basic"),
    KEY_SECRET("key_secret", "密钥", "Custom"),
    ;

    AuthType(String code, String text, String prefix) {
        this.code = code;
        this.text = text;
        this.prefix = prefix;
    }

    private final String code;
    private final String text;
    private final String prefix;

    public static AuthType from(String token) {
        if (!StringUtils.hasText(token)) {
            return USERNAME_PASSWORD;
        }
        for (AuthType authType : values()) {
            if (token.startsWith(authType.prefix)) {
                return authType;
            }
        }
        return USERNAME_PASSWORD;
    }
}
