package io.boot.fast.dao.domain.entity;

import io.boot.fast.common.domain.entity.IdBaseEntity;
import io.boot.fast.resttemplate.log.RestLog;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.CreatedDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * @author qq on 2022/3/18
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "api_log")
//@org.hibernate.annotations.Table(appliesTo = "api_log", comment = "远程接口调用日志")
public class ApiLog extends IdBaseEntity {
    private static final long serialVersionUID = 1L;

    @CreatedDate
    //@Column(columnDefinition = "datetime COMMENT '创建时间'")
    private LocalDateTime createTime;

    //@Column(name = "name", columnDefinition = "varchar(255)  NULL COMMENT '接口名'")
    private String name;

    //@Column(name = "take_time", columnDefinition = "bigint  NULL DEFAULT 0 COMMENT '耗时（毫秒）'")
    private Long takeTime;

    //@Column(name = "url", columnDefinition = "varchar(1000) NULL COMMENT '接口路径'")
    private String url;

    //@Column(name = "request", columnDefinition = "text NULL COMMENT '参数'")
    private String request;

    //@Column(name = "response", columnDefinition = "text  NULL COMMENT '响应'")
    private String response;

//    @Column(name = "status", columnDefinition = "int(9) NOT NULL DEFAULT 0 COMMENT 'http状态'")
    private Integer status;

    //@Column(name = "exception", columnDefinition = "text  NULL COMMENT '异常信息'")
    private String exception;

    public ApiLog() {

    }

    public ApiLog(RestLog body) {
        this.name = body.getName();
        this.url = body.getUrl();
        this.request = body.getRequest();
        this.response = body.getResponse();
        this.status = body.getStatus();
        this.takeTime = body.getTakeTime();
        this.exception = body.getException();
    }

    @Override
    public String cacheFormat() {
        return null;
    }
}
