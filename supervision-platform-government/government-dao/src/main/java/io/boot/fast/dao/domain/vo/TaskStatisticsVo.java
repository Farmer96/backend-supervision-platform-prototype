package io.boot.fast.dao.domain.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import io.boot.fast.common.enums.TaskStatusEnum;
import io.boot.fast.dao.domain.entity.TaskInfoLog;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Transient;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务统计
 */
@Data
public class TaskStatisticsVo {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;
    /**
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    private Long companyId;
    /**
     * 企业名称
     */
    @ApiModelProperty("企业名称")
    private String companyName;
    /**
     * 企业类型
     */
    @ApiModelProperty("企业类型")
    private String companyType;
    /**
     * 任务区域
     */
    @ApiModelProperty("任务区域")
    private String taskValidity;
    /**
     * 任务名称
     */
    @ApiModelProperty(value = "任务名称")
    private String taskName;

    /**
     * 任务编码
     */
    @ApiModelProperty(value = "任务编码")
    private String taskCode;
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
    /**
     * 任务围栏数量
     */
    @ApiModelProperty("任务围栏数量")
    private Integer fenceCount;
    /**
     * 任务车辆数量
     */
    @ApiModelProperty("任务车辆数量")
    private Integer carCount;
    /**
     * 围栏使用率
     */
    @ApiModelProperty("围栏使用率")
    private Integer fenceUsageRate;
    /**
     * 状态,字典task_status{@link TaskStatusEnum}
     */
    @ApiModelProperty(value = "状态,字典task_status")
    private Integer status;
    /**
     * 任务创建时间
     */
    @ApiModelProperty("任务创建时间")
    private LocalDateTime createTime;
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
     * 任务结束原因
     */
    @ApiModelProperty("任务结束原因")
    private String taskOverReason;

    /**
     * 任务结束时间
     */
    @ApiModelProperty(value = "任务结束时间")
    private LocalDateTime taskEndTime;

    /**
     * 任务开始时间
     */
    @ApiModelProperty(value = "任务开始时间")
    private LocalDateTime taskStartTime;


    @ApiModelProperty("中断次数")
    private Integer interruptionCount;

    @ApiModelProperty("重启次数")
    private Integer restartCount;

    @ApiModelProperty("任务情况")
    private String taskStatus;

    @ApiModelProperty("中断重启日志")
    private List<TaskInfoLog> taskInfoLogList;

}
