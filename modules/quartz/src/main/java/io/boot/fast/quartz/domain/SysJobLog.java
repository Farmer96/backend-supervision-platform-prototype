package io.boot.fast.quartz.domain;

import io.boot.fast.common.annotation.Excel;
import io.boot.fast.common.domain.entity.IdBaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.annotation.CreatedDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * 定时任务调度日志表 sys_job_log
 *
 * @author admin
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_job_log")
//@org.hibernate.annotations.Table(appliesTo = "sys_job_log", comment = "定时任务调度日志表")
public class SysJobLog extends IdBaseEntity {
    private static final long serialVersionUID = 1L;

    @CreatedDate
    //@Column(columnDefinition = "datetime COMMENT '创建时间'")
    private LocalDateTime createTime;

    /**
     * 任务名称
     */
    @Excel(name = "任务名称")
    @ApiModelProperty(value = "任务名称")
    //@Column(columnDefinition = "varchar(64) NULL COMMENT '任务名称'")
    private String jobName;

    /**
     * 任务组名
     */
    @Excel(name = "任务组名")
    @ApiModelProperty(value = "任务组名")
    //@Column(columnDefinition = "varchar(64) NULL COMMENT '任务组名'")
    private String jobGroup;

    /**
     * 调用目标字符串
     */
    @Excel(name = "调用目标字符串")
    @ApiModelProperty(value = "调用目标字符串")
    //@Column(columnDefinition = "varchar(500) NULL COMMENT '调用目标字符串'")
    private String invokeTarget;

    /**
     * 日志信息
     */
    @Excel(name = "日志信息")
    @ApiModelProperty(value = "日志信息")
    //@Column(columnDefinition = "varchar(500) NULL COMMENT '日志信息'")
    private String jobMessage;

    /**
     * 执行状态（0正常 1失败）
     */
    @Excel(name = "执行状态", readConverterExp = "0=正常,1=失败")
    @ApiModelProperty(value = "执行状态（0正常 1失败）")
    //@Column(columnDefinition = "char(1) NULL COMMENT '执行状态（0正常 1失败）'")
    private String status;

    /**
     * 异常信息
     */
    @Excel(name = "异常信息")
    @ApiModelProperty(value = "异常信息")
    //@Column(columnDefinition = "varchar(2000) NULL COMMENT '异常信息'")
    private String exceptionInfo;

    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间")
    //@Column(columnDefinition = "datetime NULL COMMENT '开始时间'")
    private LocalDateTime startTime;

    /**
     * 停止时间
     */
    @ApiModelProperty(value = "停止时间")
    //@Column(columnDefinition = "datetime NULL COMMENT '停止时间'")
    private LocalDateTime stopTime;

    @Override
    public String cacheFormat() {
        return null;
    }
}
