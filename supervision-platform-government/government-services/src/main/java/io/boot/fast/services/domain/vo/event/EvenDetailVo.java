package io.boot.fast.services.domain.vo.event;

import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.api.government.model.res.TaskErrorReviewLogRes;
import io.boot.fast.dao.domain.vo.workflow.CurrentNodeVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author qq
 */
@Data
public class EvenDetailVo {
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("任务名称")
    private String taskName;
    @ApiModelProperty("任务类型，字典task_type")
    private String taskType;
    @ApiModelProperty("任务类型文本")
    private String taskTypeText;
    @ApiModelProperty("任务环节,字典business_type")
    private String businessType;
    @ApiModelProperty("任务环节文本")
    private String businessTypeText;
    @ApiModelProperty("电子围栏")
    private String fenceName;
    @ApiModelProperty("围栏编码")
    private String fenceCode;
    @ApiModelProperty("车辆vin码")
    private String vin;
    @ApiModelProperty("任务周期（天）")
    private String taskCycle;
    @ApiModelProperty("任务周期文本")
    private String taskCycleText;
    @ApiModelProperty("异常时间")
    private LocalDateTime createTime;
    @ApiModelProperty("地区")
    private String area;
    @ApiModelProperty("偏转算法")
    private String pzAlgorithm;
    @ApiModelProperty("脱敏算法")
    private String tmAlgorithm;
    @ApiModelProperty("加密算法")
    private String jmAlgorithm;
    @ApiModelProperty("数据类型,字典task_file_type")
    private String dataType;
    @ApiModelProperty("数据类型文本")
    private String dataTypeText;
    @ApiModelProperty("数据大小(M)")
    private Double dataSize;
    @ApiModelProperty("数据地址")
    private String dataFile;
    @ApiModelProperty("采集里程（米）")
    private Double mileage;
    @ApiModelProperty("开始时间")
    private LocalDateTime startTime;
    @ApiModelProperty("结束时间")
    private LocalDateTime endTime;
    @ApiModelProperty("耗时（秒）")
    private Integer duration;
    @ApiModelProperty(value = "异常码，字典task_data_validation")
    private String errorCode;
    @ApiModelProperty(value = "异常原因")
    private String errorText;
    @ApiModelProperty(value = "安全类别，字典task_log_error_type")
    private String errorTypeCode;
    @ApiModelProperty(value = "安全类别文本")
    private String errorTypeText;
    @ApiModelProperty(value = "申述状态，字典event_appeal_status")
    private String appealStatus;
    @ApiModelProperty(value = "申诉时间")
    private LocalDateTime appealTime;
    @ApiModelProperty(value = "申述状态文本")
    private String appealStatusText;
    @ApiModelProperty(value = "申诉描述")
    private String appealDesc;
    @ApiModelProperty(value = "申诉文件")
    private String attach;
    @ApiModelProperty(value = "申诉回执")
    private String appealRemark;
    /**
     * 当前节点
     */
    @ApiModelProperty("当前审批节点")
    private CurrentNodeVo currentNode;
    /**
     * 流程ID
     */
    @ApiModelProperty("流程ID")
    private Long flowProcessId;
    @ApiModelProperty(value = "异常编码 ")
    private String exceptionCode;
    @ApiModelProperty(value = "异常类型")
    private String exceptionCategory;
    /**
     * 流程ID
     */
    @ApiModelProperty("审批日志列表")
    private List<TaskErrorReviewLogRes> logResList;
    @ApiModelProperty(value = "异常信息详情列表")
    private List<TaskErrorInfoRes> taskErrorInfoResList;
    @ApiModelProperty(value = "状态文本")
    private String statusText;
    @ApiModelProperty(value = "状态")
    private String status;
}
