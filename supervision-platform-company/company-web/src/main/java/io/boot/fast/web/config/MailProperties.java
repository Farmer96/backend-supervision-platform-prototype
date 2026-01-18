package io.boot.fast.web.config;

import cn.hutool.extra.mail.MailAccount;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author qq
 */
@Component
@ConfigurationProperties(prefix = "mail")
@Data
public class MailProperties {
    private String host;
    private Integer port;
    private String from;
    private String user;
    private String pass;
    private Boolean sslEnable=false;

    public MailAccount toMailAccount() {
        MailAccount mailAccount = new MailAccount();
        mailAccount.setHost(this.host);
        mailAccount.setPort(this.port);
        mailAccount.setFrom(this.from);
        mailAccount.setUser(this.user);
        mailAccount.setPass(this.pass);
        mailAccount.setAuth(true);
        mailAccount.setSslEnable(sslEnable);
        return mailAccount;
    }
}
