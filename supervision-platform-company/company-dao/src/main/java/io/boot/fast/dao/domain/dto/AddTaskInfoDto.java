package io.boot.fast.dao.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotEmpty;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 添加任务数据
 */
@Data
public class AddTaskInfoDto {
    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
    private Long id;

    /**
     * 任务名称
     */
    @ApiModelProperty(value = "任务名称")
    @NotEmpty
    @Length(max = 50, message = "任务名称超长,长度必须在50位以内")
    private String taskName;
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
     * 任务详情
     */
    @ApiModelProperty("任务描述")
    @NotEmpty
    @Length(max = 200, message = "任务描述长度超长,长度必须在200位以内")
    private String taskDesc;

    /**
     * 任务编码
     */
    @ApiModelProperty(value = "任务编码")
    private String taskCode;

    /**
     * 任务区域
     */
    @ApiModelProperty(value = "任务区域")
    private String taskValidity;

    /**
     * 任务范围
     */
    @ApiModelProperty(value = "任务范围")
    private String taskRange;

    /**
     * 退回时间
     */
    @ApiModelProperty("退回时间")
    private LocalDateTime returnTime;
    /**
     * 退回原因
     */
    @ApiModelProperty("退回原因")
    private String returnReason;

    /**
     * 任务围栏表
     */
    @ApiModelProperty("任务围栏表")
    private List<AddTaskFenceDto> taskFenceList;
    /**
     * 任务子类表
     */
    @ApiModelProperty("任务子类表")
    private List<AddTaskSonDto> taskSonList;
    /**
     * 任务文件表
     */
    @ApiModelProperty("任务文件表")
    private List<AddTaskFileDto> taskFileList;

    /**
     * 合规支持单位
     */
    @ApiModelProperty("合规支持单位表")
    private List<AddTaskHgComplanyDto> taskHgComplanyList;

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

    @ApiModelProperty("任务文件类型")
    private String taskFileType;

    @ApiModelProperty("任务周期类型")
    private Integer taskCycleType;

    @ApiModelProperty("任务开始时间")
    private LocalDateTime taskStartTime;

    @ApiModelProperty("任务结束时间")
    private LocalDateTime taskEndTime;

    @ApiModelProperty("合作商合作开始时间")
    private LocalDateTime cooperateStartTime;

    @ApiModelProperty("合作商合作结束时间")
    private LocalDateTime cooperateEndTime;
}
