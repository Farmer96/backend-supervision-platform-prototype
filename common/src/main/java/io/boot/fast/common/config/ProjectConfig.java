package io.boot.fast.common.config;

import io.boot.fast.common.enums.dict.EnumDictInitType;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 读取项目相关配置
 *
 * @author admin
 */
@Component
@ConfigurationProperties(prefix = "project-config")
public class ProjectConfig {
    /**
     * 项目名称
     */
    private String name;

    /**
     * 版本
     */
    private String version;

    /**
     * 版权年份
     */
    @Deprecated
    private String copyrightYear;

    /**
     * 实例演示开关
     */
    @Deprecated
    private boolean demoEnabled;

    /**
     * 上传路径
     */
    @Deprecated
    private static String profile;

    /**
     * 获取地址开关
     */
    @Deprecated
    private static boolean addressEnabled;

    /**
     * 验证码类型 math 数组计算 char 字符验证
     */
    private String captchaType;

    /**
     * 枚举字典初始化类型
     */
    private EnumDictInitType enumDictInitType = EnumDictInitType.NONE;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getCopyrightYear() {
        return copyrightYear;
    }

    public void setCopyrightYear(String copyrightYear) {
        this.copyrightYear = copyrightYear;
    }

    public boolean isDemoEnabled() {
        return demoEnabled;
    }

    public void setDemoEnabled(boolean demoEnabled) {
        this.demoEnabled = demoEnabled;
    }

    public static String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        ProjectConfig.profile = profile;
    }

    public static boolean isAddressEnabled() {
        return addressEnabled;
    }

    public void setAddressEnabled(boolean addressEnabled) {
        ProjectConfig.addressEnabled = addressEnabled;
    }

    public String getCaptchaType() {
        return captchaType;
    }

    public void setCaptchaType(String captchaType) {
        this.captchaType = captchaType;
    }

    public EnumDictInitType getEnumDictInitType() {
        return enumDictInitType;
    }

    public void setEnumDictInitType(EnumDictInitType enumDictInitType) {
        this.enumDictInitType = enumDictInitType;
    }

    /**
     * 获取导入上传路径
     */
    public static String getImportPath() {
        return getProfile() + "/import";
    }

    /**
     * 获取头像上传路径
     */
    public static String getAvatarPath() {
        return getProfile() + "/avatar";
    }

    /**
     * 获取下载路径
     */
    public static String getDownloadPath() {
        return getProfile() + "/download/";
    }

    /**
     * 获取上传路径
     */
    public static String getUploadPath() {
        return getProfile() + "/upload";
    }
}
