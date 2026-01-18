package io.boot.fast.file.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * fdfs配置信息
 *
 * @author admin
 */
@Configuration
@ConditionalOnProperty(prefix = "file-fdfs", name = "domain")
@ConfigurationProperties(prefix = "file-fdfs")
public class FdfsProperties {
    /**
     * 域名或本机访问地址
     */
    private String domain;

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

}
