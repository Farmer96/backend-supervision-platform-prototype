package io.boot.fast.api.government.model.req;

import io.boot.fast.common.enums.TaskStatusEnum;
import io.boot.fast.common.utils.validation.InsertGroup;
import io.boot.fast.common.utils.validation.UpdateGroup;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 添加任务数据
 */
@Data
public class AddTaskInfoReq {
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

    @ApiModelProperty("任务结束时间")
    private LocalDateTime taskEndTime;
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
     * 状态,字典task_status{@link TaskStatusEnum}
     */
    @ApiModelProperty(value = "状态,字典task_status")
    private Integer status;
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

    @ApiModelProperty("任务周期,字典:task_cycle")
    private Integer taskCycleType;

    /**
     * 任务详情
     */
    @ApiModelProperty("任务详情")
    private String taskDesc;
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
     * 任务围栏表
     */
    @ApiModelProperty("任务围栏表")
    private List<AddTaskFenceReq> taskFenceList;
    /**
     * 任务子类表
     */
    @ApiModelProperty("任务子类表")
    private List<AddTaskSonReq> taskSonList;

    /**
     * 任务文件表
     */
    @ApiModelProperty("任务文件表")
    private List<AddTaskFileReq> taskFileList;

    /*
     * 任务合规支持单位
     */
    @ApiModelProperty("合规支持单位")
    private List<AddTaskHgComplanyReq> taskHgComplanyList;
    /**
     * 企业ID
     */
    @ApiModelProperty("企业ID")
    private Long companyId;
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

    @ApiModelProperty("任务文件类型")
    private String taskFileType;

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

}
