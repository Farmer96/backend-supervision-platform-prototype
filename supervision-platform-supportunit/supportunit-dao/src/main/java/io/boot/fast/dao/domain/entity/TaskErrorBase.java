package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 异常数据表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(description = "异常数据表")
@TableName(value = "task_error_base")
@Entity
public class TaskErrorBase extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "主键ID")
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    private Long id;

    @ApiModelProperty(value = "任务子类编码")
    private String taskSonCode;

    @ApiModelProperty(value = "任务子类编码(业务环节)")
    private String taskCode;

    /**
     * 异常码 {@link io.boot.fast.common.constant.DictTypeConstants#TASK_DATA_VALIDATION}
     */
    @ApiModelProperty(value = "异常码，字典task_data_validation")
    private String taskErrorCode;

    /**
     * 异常信息
     */
    @ApiModelProperty(value = "异常信息")
    private String taskErrorText;

    /**
     * 异常时间
     */
    @ApiModelProperty(value = "异常时间")
    private LocalDateTime taskErrorTime;

    @ApiModelProperty(value = "任务车辆vim")
    private String carVim;

    /**
     * 车辆日志信息ID
     */
    @ApiModelProperty(value = "车辆日志信息ID")
    @NotNull(message = "车辆日志信息ID不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    private Long taskRunCarInfoId;

    /**
     * {@link io.boot.fast.common.constant.DictTypeConstants#EVENT_PROCESS_STATUS}
     */
    @ApiModelProperty(value = "处理状态 字典event_process_status")
    // @Deprecated
    // @Transient
    private String processStatus;

    /**
     * {@link io.boot.fast.common.constant.DictTypeConstants#EVENT_REPORT_STATUS}
     */
    @ApiModelProperty(value = "上报状态 字典event_report_status")
    private String reportStatus;

    /**
     * {@link io.boot.fast.common.constant.DictTypeConstants#EVENT_STATUS}
     */
    @ApiModelProperty(value = "异常状态 字典event_status")
    private String status;
    /**
     * {@link io.boot.fast.common.constant.DictTypeConstants#EVENT_APPEAL_STATUS}
     */
    @ApiModelProperty(value = "申诉状态 字典event_appeal_status")
    private String appealStatus;

    @ApiModelProperty(value = "申诉时间")
    private LocalDateTime appealTime;

    @ApiModelProperty(value = "申诉描述")
    private String appealDesc;

    @ApiModelProperty(value = "申诉回执")
    private String appealRemark;

    @ApiModelProperty(value = "申诉附件")
    private String attach;

    @ApiModelProperty(value = "审批时间")
    private LocalDateTime approvalTime;

    @ApiModelProperty("任务情况")
    private String taskStatus;

    @ApiModelProperty("问题反馈:1企业 2合规支持")
    private Integer isFeedBack;

    @ApiModelProperty(value = "问题描述")
    private String problemDesc;

    @ApiModelProperty(value = "附件名")
    private String fileName;

    @ApiModelProperty(value = "附件地址")
    private String fileUrl;

    @ApiModelProperty(value = "优先级")
    private Integer priorityLevel;

    @ApiModelProperty(value = "当前处理端 1：企业 2：合规 3：政府 ")
    private Integer currentNode;
    @ApiModelProperty(value = "异常编码 ")
    private String exceptionCode;

    @Override
    public String cacheFormat() {
        return null;
    }
}