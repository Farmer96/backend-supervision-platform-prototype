package io.boot.fast.dao.domain.entity;

import io.boot.fast.common.annotation.Excel;
import io.boot.fast.common.domain.entity.IdBaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

/**
 * 系统访问记录表 sys_logininfor
 *
 * @author admin
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_logininfor")
//@org.hibernate.annotations.Table(appliesTo = "sys_logininfor", comment = "系统访问记录表")
public class SysLogininfor extends IdBaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 用户账号
     */
    @Excel(name = "用户账号")
    //@Column(name = "user_name", columnDefinition = "varchar(50) NULL COMMENT '用户账号'")
    private String userName;

    /**
     * 登录状态 0成功 1失败
     */
    @Excel(name = "登录状态", readConverterExp = "0=成功,1=失败")
    //@Column(name = "status", columnDefinition = "varchar(10) NULL COMMENT '登录状态 0成功 1失败'")
    private String status;

    /**
     * 登录IP地址
     */
    @Excel(name = "登录地址")
    //@Column(name = "ipaddr", columnDefinition = "varchar(50) NULL COMMENT '登录地址'")
    private String ipaddr;

    /**
     * 登录地点
     */
    @Excel(name = "登录地点")
    //@Column(name = "login_location", columnDefinition = "varchar(255) NULL COMMENT '登录地点'")
    private String loginLocation;

    /**
     * 浏览器类型
     */
    @Excel(name = "浏览器")
    //@Column(name = "browser", columnDefinition = "varchar(500) NULL COMMENT '浏览器'")
    private String browser;

    /**
     * 操作系统
     */
    @Excel(name = "操作系统")
    //@Column(name = "os", columnDefinition = "varchar(100) NULL COMMENT '操作系统'")
    private String os;

    /**
     * 提示消息
     */
    @Excel(name = "提示消息")
    //@Column(name = "msg", columnDefinition = "varchar(500) NULL COMMENT '提示消息'")
    private String msg;

    /**
     * 访问时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "访问时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    //@Column(name = "login_time", columnDefinition = "datetime NULL COMMENT '提示消息'")
    private Date loginTime;

    @Override
    public String cacheFormat() {
        return null;
    }
}
