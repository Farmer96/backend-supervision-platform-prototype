package io.boot.fast.api.government.model.res;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class TaskErrorBaseRes {

    /**
     * 主键ID
     */
    @ApiModelProperty(value = "主键ID")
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
     * 车辆vim
     */
    @ApiModelProperty(value = "车辆vim")
    private String carVim;

    /**
     * 异常时间
     */
    @ApiModelProperty(value = "异常时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")  // 这里匹配你的字符串格式
    private LocalDateTime taskErrorTime;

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

    /**
     * 车辆日志信息ID
     */
    @ApiModelProperty(value = "车辆日志信息ID")
    private Long taskRunCarInfoId;

    /**
     * {@link io.boot.fast.common.constant.DictTypeConstants#EVENT_PROCESS_STATUS}
     */
    @ApiModelProperty(value = "处理状态 字典event_process_status")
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
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")  // 这里匹配你的字符串格式
    private LocalDateTime appealTime;

    @ApiModelProperty(value = "申诉描述")
    private String appealDesc;

    @ApiModelProperty(value = "申诉回执")
    private String appealRemark;

    @ApiModelProperty(value = "审批时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime approvalTime;

    @ApiModelProperty("任务情况")
    private String taskStatus;

    @ApiModelProperty("任务类型")
    private String taskType;
    @ApiModelProperty("任务类型文本")
    private String taskTypeText;
    @ApiModelProperty("任务环节,字典business_type")
    private String businessType;
    @ApiModelProperty("任务环节文本")
    private String businessTypeText;
    @ApiModelProperty("问题反馈:1企业 2合规支持")
    private Integer isFeedBack;
    @ApiModelProperty("上报状态文本")
    private String reportStatusText;
    @ApiModelProperty("异常状态文本")
    private String statusText;
    @ApiModelProperty(value = "异常码，字典task_data_validation")
    private String errorCode;
    @ApiModelProperty(value = "异常原因")
    private String errorText;
    @ApiModelProperty(value = "申述状态文本")
    private String appealStatusText;
    @ApiModelProperty(value = "安全类别，字典task_log_error_type")
    private String errorTypeCode;
    @ApiModelProperty(value = "安全类别文本")
    private String errorTypeText;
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


    // ===== 新增的：企业信息字段（你说 TaskErrorBase 本身就有，已加） =====
    @ApiModelProperty("企业ID")
    private Long companyId;

    @ApiModelProperty("企业名称")
    private String companyName;

    @ApiModelProperty("企业编码")
    private String companyCode;

    @ApiModelProperty(value = "服务企业ID")
    private Long serviceCompanyId;

    @ApiModelProperty(value = "服务名称")
    private String serviceCompanyName;

    @ApiModelProperty(value = "分页页码")
    private Integer  pageNum;

    @ApiModelProperty(value = "分页数量")
    private Integer  pageSize;

    @ApiModelProperty(value = "异常编码 ")
    private String exceptionCode;

    @ApiModelProperty(value = "异常类型")
    private String exceptionCategory;

    @ApiModelProperty("任务名称")
    private String taskName;

    @ApiModelProperty("车辆vin码")
    private String vin;

    @ApiModelProperty(value = "审批日志列表 ")
    private List<TaskErrorReviewLogRes> appealLogResList;

    @ApiModelProperty(value = "反馈时间")
    private LocalDateTime feedbackTime;

    @ApiModelProperty(value = "异常信息详情列表")
    private List<TaskErrorInfoRes> taskErrorInfoResList;
}
