package io.boot.fast.file.config;

import io.boot.fast.common.constant.Constants;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author qq on 2021/12/2
 */
@Configuration
@ConditionalOnProperty(prefix = "file-local", name = "domain")
@ConfigurationProperties(prefix = "file-local")
public class LocalFileProperties {
    /**
     * 资源映射路径 前缀
     */
    private String prefix;

    /**
     * 域名或本机访问地址
     */
    private String domain;

    /**
     * 域名或本机访问地址Fix
     */
    private String domainfix;

    /**
     * 上传文件存储在本地的根路径
     */
    private String path;

    public String getPrefix() {
        if (prefix.charAt(0) == Constants.SLASH) {
            return prefix;
        }
        return Constants.SLASH + prefix;
    }

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public void setDomainfix(String domain)
    {
        this.domainfix = domain;
    }

    public String getDomainfix() {
        return this.domainfix;
    }
}
