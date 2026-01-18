package io.boot.fast.quartz.domain;

import io.boot.fast.common.annotation.Excel;
import io.boot.fast.common.constant.ScheduleConstants;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.StringUtils;
import io.boot.fast.quartz.util.CronUtils;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.Date;

/**
 * 定时任务调度表 sys_job
 *
 * @author admin
 */
@ApiModel("定时任务调度")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "sys_job")
//@org.hibernate.annotations.Table(appliesTo = "sys_job", comment = "定时任务调度表")
public class SysJob extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 任务名称
     */
    @Excel(name = "任务名称")
    @ApiModelProperty(value = "任务名称")
    @NotBlank(message = "任务名称不能为空")
    @Size(min = 0, max = 64, message = "任务名称不能超过64个字符")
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
    @NotBlank(message = "调用目标字符串不能为空")
    @Size(min = 0, max = 500, message = "调用目标字符串长度不能超过500个字符")
    //@Column(columnDefinition = "varchar(500) NULL COMMENT '调用目标字符串'")
    private String invokeTarget;

    /**
     * cron执行表达式
     */
    @Excel(name = "执行表达式 ")
    @ApiModelProperty(value = "cron执行表达式")
    @NotBlank(message = "Cron执行表达式不能为空")
    @Size(min = 0, max = 255, message = "Cron执行表达式不能超过255个字符")
    //@Column(columnDefinition = "varchar(255) NULL COMMENT 'cron执行表达式'")
    private String cronExpression;

    /**
     * cron计划策略
     */
    @Excel(name = "计划策略 ", readConverterExp = "0=默认,1=立即触发执行,2=触发一次执行,3=不触发立即执行")
    @ApiModelProperty(value = "cron计划策略。0=默认,1=立即触发执行,2=触发一次执行,3=不触发立即执行")
    //@Column(columnDefinition = "varchar(20) NULL COMMENT 'cron计划策略。0=默认,1=立即触发执行,2=触发一次执行,3=不触发立即执行'")
    private String misfirePolicy = ScheduleConstants.MISFIRE_DEFAULT;

    /**
     * 是否并发执行（0允许 1禁止）
     */
    @Excel(name = "并发执行", readConverterExp = "0=允许,1=禁止")
    @ApiModelProperty(value = "是否并发执行（0允许 1禁止）")
    //@Column(columnDefinition = "char(1) NULL COMMENT '是否并发执行（0允许 1禁止）'")
    private String concurrent;

    /**
     * 任务状态（0正常 1暂停）
     */
    @Excel(name = "任务状态", readConverterExp = "0=正常,1=暂停")
    @ApiModelProperty(value = "任务状态（0正常 1暂停）")
    //@Column(columnDefinition = "char(1) NULL COMMENT '任务状态（0正常 1暂停）'")
    private String status;

    /**
     * 备注
     */
    @Size(min = 0, max = 500, message = "备注不能超过500个字符")
    //@Column(columnDefinition = "varchar(500) NULL COMMENT '备注'")
    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    public Date getNextValidTime() {
        if (StringUtils.isNotEmpty(cronExpression)) {
            return CronUtils.getNextExecution(cronExpression);
        }
        return null;
    }

    @Override
    public String cacheFormat() {
        return null;
    }
}
