package io.boot.fast.services.domain.vo.event;

import io.boot.fast.api.government.model.res.TaskErrorInfoRes;
import io.boot.fast.dao.domain.entity.TaskErrorReviewLog;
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
    @ApiModelProperty("任务周期")
    private String taskCycle;
    @ApiModelProperty("任务周期")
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
    @ApiModelProperty("数据大小")
    private Double dataSize;
    @ApiModelProperty("数据地址")
    private String dataFile;
    @ApiModelProperty("采集里程")
    private Double mileage;
    @ApiModelProperty("开始时间")
    private LocalDateTime startTime;
    @ApiModelProperty("结束时间")
    private LocalDateTime endTime;
    @ApiModelProperty("耗时")
    private Integer duration;
    @ApiModelProperty("异常状态,字典event_status")
    private String status;
    @ApiModelProperty("异常状态文本")
    private String statusText;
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
    @ApiModelProperty(value = "申述状态文本")
    private String appealStatusText;
    @ApiModelProperty(value = "申诉描述")
    private String appealDesc;
    @ApiModelProperty(value = "申诉回执")
    private String appealRemark;
    @ApiModelProperty(value = "申述时间")
    private LocalDateTime appealTime;
    @ApiModelProperty(value = "审批时间")
    private LocalDateTime approvalTime;
    @ApiModelProperty(value = "申诉附件")
    private String attach;
    @ApiModelProperty(value = "异常类型")
    private String exceptionCategory;
    @ApiModelProperty(value = "异常编码 ")
    private String exceptionCode;
    @ApiModelProperty(value = "审批日志列表 ")
    private List<TaskErrorReviewLog> appealLogList;
    @ApiModelProperty(value = "异常信息详情列表")
    private List<TaskErrorInfoRes> taskErrorInfoResList;
}
