package io.boot.fast.common.enums;

import io.boot.fast.common.exception.BusinessException;
import io.boot.fast.common.utils.spring.SpringUtils;

import java.util.Arrays;
import java.util.Optional;

/**
 * @author qq on 2021/11/16
 */
public enum ProfileType {
    /**
     * 开发
     */
    DEV,
    /**
     * 测试
     */
    TEST,
    /**
     * 预发布
     */
    READY,
    /**
     * 生产
     */
    PROD;

    public static ProfileType from(String profile) {
        Optional<ProfileType> activeProfile = Arrays.stream(ProfileType.values()).filter(x -> x.name().equalsIgnoreCase(profile)).findFirst();
        return activeProfile.orElseThrow(() -> new BusinessException("未配置正确的环境变量"));
    }

    private static ProfileType active = null;

    public static ProfileType getActiveProfile() {
        if (active == null) {
            active = from(SpringUtils.getActiveProfile());
        }
        return active;
    }
}
