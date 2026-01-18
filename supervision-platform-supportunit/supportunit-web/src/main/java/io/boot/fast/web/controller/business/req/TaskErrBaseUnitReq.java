package io.boot.fast.web.controller.business.req;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskErrBaseUnitReq {

    @ApiModelProperty(value = "公司id")
    private Long companyId;

    @ApiModelProperty(value = "任务子类编码")
    private String taskSonCode;

    @ApiModelProperty(value = "任务子类编码(业务环节)")
    private String taskCode;

    @ApiModelProperty("任务类型")
    private String taskType;

    @ApiModelProperty(value = "问题优先级")
    private Integer priorityLevel;

    /**
     * 异常码 {@link io.boot.fast.common.constant.DictTypeConstants#TASK_DATA_VALIDATION}
     */
    @ApiModelProperty(value = "异常码，字典task_data_validation")
    private String taskErrorCode;

    @ApiModelProperty("风险等级")
    private String taskErrorLevel;

    @ApiModelProperty(value = "任务车辆vim")
    private String carVim;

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

    @ApiModelProperty("问题反馈:1企业 2合规支持")
    private String isFeedBack;

    @ApiModelProperty(value = "分页页码")
    private Integer  pageNum;

    @ApiModelProperty(value = "分页数量")
    private Integer  pageSize;

    @ApiModelProperty(value = "异常编码 ")
    private String exceptionCode;

    @ApiModelProperty("企业名名称")
    private String companyName;

    @ApiModelProperty(value = "企业编码")
    private String companyCode;

    @ApiModelProperty(value = "服务企业ID")
    private Long serviceCompanyId;

    @ApiModelProperty(value = "服务名称")
    private String serviceCompanyName;
}
