package io.boot.fast.dao.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.boot.fast.common.domain.entity.BaseEntity;
import io.boot.fast.common.enums.TaskStatusEnum;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.boot.fast.dao.domain.vo.workflow.FlowProcessVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;


/**
 * 采集任务表
 *
 * @TableName task_info
 */
@ApiModel(description = "采集任务表")
@Table(name = "task_info")
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
public class TaskInfo extends BaseEntity implements Serializable {
    /**
     * 主键ID
     */
    @NotNull(message = "主键ID不能为空", groups = {UpdateGroup.class})
    @ApiModelProperty(value = "主键ID")
    @TableId(type = IdType.INPUT)
    private Long id;

    /**
     * 任务名称
     */
    @ApiModelProperty(value = "任务名称")
    private String taskName;

    /**
     * 任务编码
     */
    @ApiModelProperty(value = "任务编码")
    @NotBlank(message = "任务编码不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    private String taskCode;

    /**
     *
     */
    @ApiModelProperty(value = "")
    private String taskGouname;

    /**
     *
     */
    @ApiModelProperty(value = "")
    private Integer taskGroupId;

    /**
     * 流程ID
     */
    @ApiModelProperty(value = "流程ID")
    private Long taskProcessId;

    /**
     * 流程状态
     */
    @ApiModelProperty(value = "流程状态")
    private Integer taskProcessStatus;

    /**
     * 任务开始时间
     */
    @ApiModelProperty(value = "任务开始时间")
    private LocalDateTime taskStartTime;

    /**
     * 任务区域
     *
     * @deprecated 使用 {@link #cityCode}
     */
    @ApiModelProperty(value = "任务区域")
    @Deprecated
    private String taskValidity;

    /**
     * 任务范围
     */
    @ApiModelProperty(value = "任务范围")
    private String taskRange;

    /**
     * 状态,字典task_status{@link TaskStatusEnum}
     */
    @ApiModelProperty(value = "状态,字典task_status")
    private Integer status;

    /**
     * 关闭原因
     */
    @ApiModelProperty("关闭原因")
    private String closeReason;

    /**
     * 任务类型,字典task_type
     */
    @ApiModelProperty("任务类型,字典task_type")
    private Integer taskType;
    /**
     * 任务周期,字典:task_cycle
     */
    @ApiModelProperty("任务周期,字典:task_cycle")
    private Integer taskCycle;

    @ApiModelProperty("任务周期类型：0 是指定  1 是自定义周期")
    private Integer taskCycleType;
    /**
     * 任务详情
     */
    @ApiModelProperty("任务详情")
    private String taskDesc;

    /**
     * 任务围栏表
     */
    @ApiModelProperty("任务围栏表")
    @TableField(exist = false)
    @Transient
    private List<TaskFence> taskFenceList;

    /**
     * 日志数量
     */
    @ApiModelProperty("日志数量")
    @TableField(exist = false)
    @Transient
    private Integer logCount;

    /**
     * 任务子类表
     */
    @ApiModelProperty("任务子类表")
    @TableField(exist = false)
    @Transient
    private List<TaskSon> taskSonList;
    /**
     * 任务文件表
     */
    @ApiModelProperty("任务文件表")
    @TableField(exist = false)
    @Transient
    private List<TaskFile> taskFileList;

    /**
     * 任务文件表
     */
    @ApiModelProperty("合规支持单位表")
    @TableField(exist = false)
    @Transient
    private List<TaskHgComplany> taskHgComplanyList;

    /**
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    @NotNull(message = "企业ID不能为空", groups = {InsertGroup.class, UpdateGroup.class})
    private Long companyId;

    /**
     * 企业类型
     */
    @ApiModelProperty("企业类型")
    @TableField(exist = false)
    @Transient
    private String companyType;
    /**
     * 企业名称
     */
    @ApiModelProperty("企业名称")
    @TableField(exist = false)
    @Transient
    private String companyName;

    /**
     * 当前节点
     */
    @ApiModelProperty("当前审批节点")
    @TableField(exist = false)
    @Transient
    private CurrentNodeVo currentNode;

    /**
     * 退回时间
     */
    @ApiModelProperty("退回时间")
    private LocalDateTime returnTime;

    /**
     * 审批时间
     */
    @ApiModelProperty("审批时间")
    private LocalDateTime approvalTime;

    /**
     * 退回原因
     */
    @ApiModelProperty("退回原因")
    private String returnReason;
    /**
     * 围栏数量
     */
    @ApiModelProperty("围栏数量")
    @TableField(exist = false)
    @Transient
    private Integer fenceCount;
    /**
     * 围栏使用率
     */
    @ApiModelProperty("围栏使用率")
    @TableField(exist = false)
    @Transient
    private Integer fenceUsageRate;
    /**
     * 车辆数量
     */
    @ApiModelProperty("车辆数量")
    @TableField(exist = false)
    @Transient
    private Integer carCount;
    /**
     * 区域编码
     */
    @ApiModelProperty("区域编码")
    private String cityCode;
    /**
     * 区域名称
     */
    @ApiModelProperty("区域名称")
    private String cityName;

    /**
     * 删除状态,0:删除,1:正常
     */
    @ApiModelProperty("删除状态,0:删除,1:正常")
    private Integer deleteFlag;

    /**
     * 合规支持方
     */
    @ApiModelProperty("合规支持方")
    private String taskHgCompany;

    /**
     * 合规业务名称
     */
    @ApiModelProperty("合规业务名称")
    private String taskHgBusinessName;

    /**
     * 任务结束原因
     */
    @ApiModelProperty("任务结束原因")
    private String taskOverReason;

    /**
     * 任务结束时间
     */
    @ApiModelProperty(value = "任务结束时间")
    private LocalDateTime taskEndTime;

    @ApiModelProperty("中断次数")
    @TableField(exist = false)
    @Transient
    private Integer interruptionCount;

    @ApiModelProperty("重启次数")
    @TableField(exist = false)
    @Transient
    private Integer restartCount;

    /**
     * 流程日志
     */
    @Transient
    @TableField(exist = false)
    @ApiModelProperty(value = "流程日志")
    private FlowProcessVo flowProcessVo;

    /**
     * 中断重启日志
     */
    @Transient
    @TableField(exist = false)
    @ApiModelProperty(value = "中断重启日志")
    private List<TaskInfoLog> taskInfoLogList;

    @ApiModelProperty("任务文件类型")
    private String taskFileType;

    @Override
    public String cacheFormat() {
        return null;
    }
}